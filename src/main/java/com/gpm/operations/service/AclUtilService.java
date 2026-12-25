package com.gpm.operations.service;

import com.gpm.operations.client.UserContactRestClient;
import com.gpm.operations.domain.AclEntry;
import com.gpm.operations.domain.AclSid;
import com.gpm.operations.domain.enumeration.AclPermission;
import com.gpm.operations.repository.AclEntryRepository;
import com.gpm.operations.repository.AclSidRepository;
import com.gpm.operations.security.SecurityUtils;
import java.util.*;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.acls.model.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AclUtilService {

    public static final String SID_USER = "USER";
    public static final String SID_ROLE = "ROLE";
    public static final String SID_CLIENT = "CLIENT";

    private final Logger log = LoggerFactory.getLogger(AclUtilService.class);

    private final AclEntryRepository aclEntryRepository;
    private final AclSidRepository aclSidRepository;
    private final UserContactRestClient userContactRestClient;

    public AclUtilService(AclEntryRepository aclEntryRepository, AclSidRepository aclSidRepository) {
        this(aclEntryRepository, aclSidRepository, null);
    }

    @Autowired
    public AclUtilService(
        AclEntryRepository aclEntryRepository,
        AclSidRepository aclSidRepository,
        UserContactRestClient userContactRestClient
    ) {
        this.aclEntryRepository = aclEntryRepository;
        this.aclSidRepository = aclSidRepository;
        this.userContactRestClient = userContactRestClient;
    }

    // ---------------------------------------------------------------------
    // SID management
    // ---------------------------------------------------------------------

    /** Get an existing SID or create it. */
    public AclSid getOrCreateSid(String sidType, String sidValue) {
        String normalizedValue = normalizeSidValue(sidType, sidValue);
        if (normalizedValue == null) {
            throw new IllegalArgumentException("SID value must not be null or blank for type " + sidType);
        }
        return aclSidRepository
            .findBySidTypeAndSidValue(sidType, normalizedValue)
            .orElseGet(() -> {
                AclSid sid = new AclSid();
                sid.setSidType(sidType);
                sid.setSidValue(normalizedValue);
                sid.setSidKey(sidType + ":" + normalizedValue);
                return aclSidRepository.save(sid);
            });
    }

    /** All SIDs that represent the current user: USER sid + dynamic CLIENT SIDs. */
    @Transactional(readOnly = true)
    public List<AclSid> getCurrentUserSids() {
        Optional<String> loginOpt = SecurityUtils.getCurrentUserLogin().map(String::trim).filter(s -> !s.isEmpty());
        if (loginOpt.isEmpty()) {
            return Collections.emptyList();
        }
        String rawLogin = loginOpt.get();
        String normalizedLogin = rawLogin.toLowerCase(Locale.ROOT);

        Map<Long, AclSid> sidsById = new LinkedHashMap<>();
        Set<String> userValues = new LinkedHashSet<>();
        userValues.add(normalizedLogin);
        userValues.add(rawLogin);
        aclSidRepository.findBySidTypeAndSidValueIn(SID_USER, userValues).forEach(sid -> sidsById.put(sid.getId(), sid));

        Set<String> clientCodes = resolveClientCodesForLogin(rawLogin);
        if (!clientCodes.isEmpty()) {
            aclSidRepository.findBySidTypeAndSidValueIn(SID_CLIENT, clientCodes).forEach(sid -> sidsById.put(sid.getId(), sid));
        }

        return new ArrayList<>(sidsById.values());
    }

    private Set<String> resolveClientCodesForLogin(String login) {
        if (userContactRestClient == null || login == null || login.isBlank()) {
            return Collections.emptySet();
        }
        try {
            List<String> codes = userContactRestClient.getClientCodesByLogin(login.trim());
            if (codes == null || codes.isEmpty()) {
                return Collections.emptySet();
            }
            return codes
                .stream()
                .filter(Objects::nonNull)
                .map(c -> c.trim().toLowerCase(Locale.ROOT))
                .filter(c -> !c.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        } catch (RuntimeException ex) {
            log.warn("Unable to resolve client SIDs from projectService for login={}: {}", login, ex.getMessage());
            return Collections.emptySet();
        }
    }

    private String normalizeSidValue(String sidType, String sidValue) {
        if (sidValue == null) {
            return null;
        }
        String trimmed = sidValue.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (SID_USER.equals(sidType) || SID_CLIENT.equals(sidType)) {
            return trimmed.toLowerCase(Locale.ROOT);
        }
        return trimmed;
    }

    // ---------------------------------------------------------------------
    // GRANT
    // ---------------------------------------------------------------------

    /** Grant (or update) a permission for a sid on an object. */
    public AclEntry grantPermission(String objectType, Long objectId, String sidType, String sidValue, AclPermission permission) {
        AclSid sid = getOrCreateSid(sidType, sidValue);

        AclEntry entry = aclEntryRepository
            .findByObjectTypeAndObjectIdAndSidId(objectType, objectId, sid.getId())
            .orElseGet(() -> {
                AclEntry e = new AclEntry();
                e.setObjectType(objectType);
                e.setObjectId(objectId);
                e.setSidId(sid.getId());
                e.setCanRead(false);
                e.setCanWrite(false);
                return e;
            });

        applyPermission(entry, permission, true);
        return aclEntryRepository.save(entry);
    }

    public AclEntry grantToUser(String objectType, Long objectId, String login, AclPermission permission) {
        String normalizedLogin = login == null ? null : login.trim().toLowerCase(Locale.ROOT);
        return grantPermission(objectType, objectId, SID_USER, normalizedLogin, permission);
    }

    public AclEntry grantToRole(String objectType, Long objectId, String role, AclPermission permission) {
        return grantPermission(objectType, objectId, SID_ROLE, role, permission);
    }

    public AclEntry grantToClient(String objectType, Long objectId, String clientCode, AclPermission permission) {
        return grantPermission(objectType, objectId, SID_CLIENT, clientCode, permission);
    }

    /**
     * Synchronizes client-level READ permissions on an object with the active client codes
     * (e.g. Client Demandeur + Client Finale). Stale CLIENT SIDs are removed.
     */
    public void syncClientReadPermissions(String objectType, Long objectId, Collection<String> activeClientCodes) {
        Set<String> normalizedCodes = activeClientCodes == null
            ? Collections.emptySet()
            : activeClientCodes
                .stream()
                .filter(Objects::nonNull)
                .map(code -> code.trim().toLowerCase(Locale.ROOT))
                .filter(code -> !code.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));

        List<AclEntry> existingEntries = aclEntryRepository.findByObjectTypeAndObjectId(objectType, objectId);
        List<Long> existingSidIds = existingEntries.stream().map(AclEntry::getSidId).distinct().collect(Collectors.toList());
        Map<Long, AclSid> sidsById = existingSidIds.isEmpty()
            ? Collections.emptyMap()
            : aclSidRepository.findByIdIn(existingSidIds).stream().collect(Collectors.toMap(AclSid::getId, s -> s));

        Set<String> alreadyReadableCodes = new HashSet<>();
        for (AclEntry entry : existingEntries) {
            AclSid sid = sidsById.get(entry.getSidId());
            if (sid == null || !SID_CLIENT.equals(sid.getSidType())) {
                continue;
            }
            String code = sid.getSidValue();
            if (!normalizedCodes.contains(code)) {
                aclEntryRepository.delete(entry);
            } else if (Boolean.TRUE.equals(entry.getCanRead())) {
                alreadyReadableCodes.add(code);
            }
        }

        for (String code : normalizedCodes) {
            if (!alreadyReadableCodes.contains(code)) {
                grantToClient(objectType, objectId, code, AclPermission.READ);
            }
        }
    }

    /** Grant full access (read + write) — typically used for the creator/owner. */
    public AclEntry grantOwner(String objectType, Long objectId, String login) {
        AclEntry entry = grantToUser(objectType, objectId, login, AclPermission.READ);
        applyPermission(entry, AclPermission.WRITE, true);
        return aclEntryRepository.save(entry);
    }

    // ---------------------------------------------------------------------
    // REVOKE
    // ---------------------------------------------------------------------

    /** Revoke one permission. If no permission remains, the entry is deleted. */
    public void revokePermission(String objectType, Long objectId, String sidType, String sidValue, AclPermission permission) {
        String normalizedValue = normalizeSidValue(sidType, sidValue);
        if (normalizedValue == null) {
            return;
        }
        aclSidRepository
            .findBySidTypeAndSidValue(sidType, normalizedValue)
            .ifPresent(sid ->
                aclEntryRepository
                    .findByObjectTypeAndObjectIdAndSidId(objectType, objectId, sid.getId())
                    .ifPresent(entry -> {
                        applyPermission(entry, permission, false);
                        if (!Boolean.TRUE.equals(entry.getCanRead()) && !Boolean.TRUE.equals(entry.getCanWrite())) {
                            aclEntryRepository.delete(entry);
                        } else {
                            aclEntryRepository.save(entry);
                        }
                    })
            );
    }

    /** Remove every permission entry a sid has on an object. */
    public void revokeAllForSid(String objectType, Long objectId, String sidType, String sidValue) {
        String normalizedValue = normalizeSidValue(sidType, sidValue);
        if (normalizedValue == null) {
            return;
        }
        aclSidRepository
            .findBySidTypeAndSidValue(sidType, normalizedValue)
            .ifPresent(sid ->
                aclEntryRepository
                    .findByObjectTypeAndObjectIdAndSidId(objectType, objectId, sid.getId())
                    .ifPresent(aclEntryRepository::delete)
            );
    }

    /** Delete the whole ACL of an object — call this when the object itself is deleted. */
    public void deleteAcl(String objectType, Long objectId) {
        aclEntryRepository.deleteByObjectTypeAndObjectId(objectType, objectId);
    }

    // ---------------------------------------------------------------------
    // CHECK
    // ---------------------------------------------------------------------

    /** Does the CURRENT user have this permission on this object? (USER sid + ROLE sids) */
    @Transactional(readOnly = true)
    public boolean hasPermission(String objectType, Long objectId, AclPermission permission) {
        List<Long> sidIds = getCurrentUserSids().stream().map(AclSid::getId).collect(Collectors.toList());
        if (sidIds.isEmpty()) return false;

        return aclEntryRepository
            .findByObjectTypeAndObjectId(objectType, objectId)
            .stream()
            .filter(e -> sidIds.contains(e.getSidId()))
            .anyMatch(e -> checkPermission(e, permission));
    }

    /** Does a SPECIFIC login (plus its roles) have this permission? Useful for admin screens. */
    @Transactional(readOnly = true)
    public boolean hasPermission(String objectType, Long objectId, AclPermission permission, String login, Collection<String> roles) {
        List<Long> sidIds = new ArrayList<>();
        String normalizedLogin = normalizeSidValue(SID_USER, login);
        if (normalizedLogin != null) {
            aclSidRepository
                .findBySidTypeAndSidValue(SID_USER, normalizedLogin)
                .map(AclSid::getId)
                .ifPresent(sidIds::add);
            Set<String> clientCodes = resolveClientCodesForLogin(normalizedLogin);
            if (!clientCodes.isEmpty()) {
                aclSidRepository.findBySidTypeAndSidValueIn(SID_CLIENT, clientCodes).stream().map(AclSid::getId).forEach(sidIds::add);
            }
        }
        if (roles != null) {
            for (String role : roles) {
                aclSidRepository.findBySidTypeAndSidValue(SID_ROLE, role).map(AclSid::getId).ifPresent(sidIds::add);
            }
        }
        if (sidIds.isEmpty()) {
            return false;
        }
        return aclEntryRepository
            .findByObjectTypeAndObjectId(objectType, objectId)
            .stream()
            .filter(e -> sidIds.contains(e.getSidId()))
            .anyMatch(e -> checkPermission(e, permission));
    }

    public boolean canRead(String objectType, Long objectId) {
        return hasPermission(objectType, objectId, AclPermission.READ);
    }

    public boolean canWrite(String objectType, Long objectId) {
        return hasPermission(objectType, objectId, AclPermission.WRITE);
    }

    /**
     * Resolves both READ and WRITE permissions for a single object using a single SID lookup and single ACL query.
     *
     * @return boolean array {@code [canRead, canWrite]}
     */
    @Transactional(readOnly = true)
    public boolean[] resolvePermissions(String objectType, Long objectId) {
        if (objectId == null) {
            return new boolean[] { false, false };
        }
        List<Long> sidIds = getCurrentUserSids().stream().map(AclSid::getId).collect(Collectors.toList());
        if (sidIds.isEmpty()) {
            return new boolean[] { false, false };
        }
        boolean canRead = false;
        boolean canWrite = false;
        for (AclEntry entry : aclEntryRepository.findByObjectTypeAndObjectIdAndSidIdIn(objectType, objectId, sidIds)) {
            if (Boolean.TRUE.equals(entry.getCanWrite())) {
                canWrite = true;
                canRead = true;
                break;
            }
            if (Boolean.TRUE.equals(entry.getCanRead())) {
                canRead = true;
            }
        }
        return new boolean[] { canRead, canWrite };
    }

    /**
     * Batch-resolves READ and WRITE permissions for many objects in a single SID lookup and single SQL query.
     *
     * @return map from objectId to {@code [canRead, canWrite]}
     */
    @Transactional(readOnly = true)
    public Map<Long, boolean[]> resolvePermissionsBatch(String objectType, Collection<Long> objectIds) {
        if (objectIds == null || objectIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> sidIds = getCurrentUserSids().stream().map(AclSid::getId).collect(Collectors.toList());
        if (sidIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, boolean[]> permissions = new HashMap<>();
        for (AclEntry entry : aclEntryRepository.findByObjectTypeAndObjectIdInAndSidIdIn(objectType, objectIds, sidIds)) {
            boolean[] flags = permissions.computeIfAbsent(entry.getObjectId(), id -> new boolean[] { false, false });
            if (Boolean.TRUE.equals(entry.getCanWrite())) {
                flags[0] = true;
                flags[1] = true;
            } else if (Boolean.TRUE.equals(entry.getCanRead())) {
                flags[0] = true;
            }
        }
        return permissions;
    }

    // ---------------------------------------------------------------------
    // READ / LIST
    // ---------------------------------------------------------------------

    /** Full ACL of one object (for a "permissions" tab in the UI). */
    @Transactional(readOnly = true)
    public List<AclEntry> getAcl(String objectType, Long objectId) {
        return aclEntryRepository.findByObjectTypeAndObjectId(objectType, objectId);
    }

    /**
     * IDs of all objects of a type the current user can access with the given permission.
     * Use this to filter list endpoints (join in the service or pass to a repository IN query).
     */
    @Transactional(readOnly = true)
    public Set<Long> getAccessibleObjectIds(String objectType, AclPermission permission) {
        List<Long> sidIds = getCurrentUserSids().stream().map(AclSid::getId).collect(Collectors.toList());
        if (sidIds.isEmpty()) return Collections.emptySet();

        return aclEntryRepository
            .findByObjectTypeAndSidIdIn(objectType, sidIds)
            .stream()
            .filter(e -> checkPermission(e, permission))
            .map(AclEntry::getObjectId)
            .collect(Collectors.toSet());
    }

    /** Copy the ACL when duplicating an object. */
    public void copyAcl(String objectType, Long sourceId, Long targetId) {
        aclEntryRepository
            .findByObjectTypeAndObjectId(objectType, sourceId)
            .forEach(e -> {
                AclEntry copy = new AclEntry();
                copy.setObjectType(objectType);
                copy.setObjectId(targetId);
                copy.setSidId(e.getSidId());
                copy.setCanRead(e.getCanRead());
                copy.setCanWrite(e.getCanWrite());
                aclEntryRepository.save(copy);
            });
    }

    /** Downgrade every entry of an object to READ only (removes all WRITE rights). */
    public void makeReadOnlyForAll(String objectType, Long objectId) {
        aclEntryRepository
            .findByObjectTypeAndObjectId(objectType, objectId)
            .forEach(e -> {
                e.setCanRead(true);
                e.setCanWrite(false);
                aclEntryRepository.save(e);
            });
    }

    // ---------------------------------------------------------------------
    // internals
    // ---------------------------------------------------------------------

    private void applyPermission(AclEntry entry, AclPermission permission, boolean value) {
        switch (permission) {
            case READ -> entry.setCanRead(value);
            case WRITE -> entry.setCanWrite(value);
        }
    }

    private boolean checkPermission(AclEntry entry, AclPermission permission) {
        // WRITE implies READ, like in classic ACLs
        return switch (permission) {
            case READ -> Boolean.TRUE.equals(entry.getCanRead()) || Boolean.TRUE.equals(entry.getCanWrite());
            case WRITE -> Boolean.TRUE.equals(entry.getCanWrite());
        };
    }
}
