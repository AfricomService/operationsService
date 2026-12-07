package com.gpm.operations.service;

import com.gpm.operations.client.FinanceRestClient;
import com.gpm.operations.client.UserContactRestClient;
import com.gpm.operations.domain.WorkOrder;
import com.gpm.operations.domain.WorkOrderTechniciens;
import com.gpm.operations.domain.enumeration.AclPermission;
import com.gpm.operations.domain.enumeration.StatutWO;
import com.gpm.operations.repository.WorkOrderTechniciensRepository;
import com.gpm.operations.security.AuthoritiesConstants;
import com.gpm.operations.security.SecurityUtils;
import com.gpm.operations.service.dto.AffaireAclInfoDTO;
import com.gpm.operations.service.dto.AutreResponsableDTO;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Centralizes ACL resolution and state-driven permission updates for {@link WorkOrder}.
 */
@Service
@Transactional
public class WorkOrderAclService {

    public static final String OBJECT_TYPE = "WORKORDER";

    private static final String ROLE_MANAGER = "MANAGER";
    private static final String ROLE_LOGISTIQUE = "LOGISTIQUE";
    private static final String ROLE_DIRECTION = "DIRECTION";
    private static final String ROLE_ACHAT = "ACHAT";

    private final Logger log = LoggerFactory.getLogger(WorkOrderAclService.class);

    private final AclUtilService aclUtilService;
    private final UserContactRestClient userContactRestClient;
    private final FinanceRestClient financeRestClient;
    private final WorkOrderTechniciensRepository workOrderTechniciensRepository;

    public WorkOrderAclService(
        AclUtilService aclUtilService,
        UserContactRestClient userContactRestClient,
        FinanceRestClient financeRestClient,
        WorkOrderTechniciensRepository workOrderTechniciensRepository
    ) {
        this.aclUtilService = aclUtilService;
        this.userContactRestClient = userContactRestClient;
        this.financeRestClient = financeRestClient;
        this.workOrderTechniciensRepository = workOrderTechniciensRepository;
    }

    /**
     * Enforces read access on a WorkOrder (ADMIN bypasses ACL).
     */
    @Transactional(readOnly = true)
    public void assertRead(Long workOrderId) {
        if (!canRead(workOrderId)) {
            throw new AccessDeniedException("Pas d'accès en lecture au work order " + workOrderId);
        }
    }

    /**
     * Enforces write access on a WorkOrder (ADMIN bypasses ACL).
     */
    @Transactional(readOnly = true)
    public void assertWrite(Long workOrderId) {
        if (!canWrite(workOrderId)) {
            throw new AccessDeniedException("Pas d'accès en écriture au work order " + workOrderId);
        }
    }

    @Transactional(readOnly = true)
    public boolean canRead(Long workOrderId) {
        return (
            SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN) || aclUtilService.canRead(OBJECT_TYPE, workOrderId)
        );
    }

    @Transactional(readOnly = true)
    public boolean canWrite(Long workOrderId) {
        return (
            SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN) || aclUtilService.canWrite(OBJECT_TYPE, workOrderId)
        );
    }

    /**
     * Applies the ACL matrix matching the WorkOrder's current {@link StatutWO}.
     * Downgrades existing entries to READ first so historical actors retain READ visibility across transitions and returns.
     */
    public void applyAclForState(WorkOrder wo, StatutWO statut) {
        if (wo == null || wo.getId() == null) {
            return;
        }
        StatutWO effectiveStatut = statut != null ? statut : StatutWO.Creation;
        Long woId = wo.getId();
        ActorSubjects actors = resolveActors(wo);

        // Preserve accumulated READ history while stripping stale WRITE rights before re-granting step authors.
        aclUtilService.makeReadOnlyForAll(OBJECT_TYPE, woId);

        switch (effectiveStatut) {
            case Creation -> {
                grantWriteAndRead(woId, actors.creationAuthors());
                grantReadOnly(woId, actors.baseReaders());
            }
            case ExecutionTravaux -> {
                grantWriteAndRead(woId, actors.creationAuthors());
                grantReadOnly(woId, actors.baseReaders());
                grantReadOnly(woId, actors.managerSocieteIntermediaire);
                grantReadOnly(woId, actors.clientContacts);
                grantReadOnly(woId, actors.woTechniciens);
                grantReadOnly(woId, actors.achatCompany);
            }
            case VerificationWO -> {
                grantWriteAndRead(woId, actors.valideurAndCoordinateur());
                grantReadOnly(woId, actors.creationAuthors());
                grantReadOnly(woId, actors.baseReaders());
                grantReadOnly(woId, actors.managerSocieteIntermediaire);
                grantReadOnly(woId, actors.clientContacts);
                grantReadOnly(woId, actors.woTechniciens);
            }
            case ValidationTechnique -> {
                grantWriteAndRead(woId, actors.directionTechniqueCompany);
                grantReadOnly(woId, actors.creationAuthors());
                grantReadOnly(woId, actors.baseReadersExcludingDirection());
                grantReadOnly(woId, actors.managerSocieteIntermediaire);
                grantReadOnly(woId, actors.clientContacts);
                grantReadOnly(woId, actors.woTechniciens);
            }
            case ValidationRessources -> {
                grantWriteAndRead(woId, actors.logistiqueCompany);
                grantReadOnly(woId, actors.creationAuthors());
                grantReadOnly(woId, actors.baseReaders());
                grantReadOnly(woId, actors.managerSocieteIntermediaire);
                grantReadOnly(woId, actors.clientContacts);
                grantReadOnly(woId, actors.woTechniciens);
            }
            case Facturation -> {
                grantWriteAndRead(woId, actors.achatCompany);
                grantReadOnly(woId, actors.creationAuthors());
                grantReadOnly(woId, actors.baseReaders());
                grantReadOnly(woId, actors.managerSocieteIntermediaire);
                grantReadOnly(woId, actors.clientContacts);
                grantReadOnly(woId, actors.woTechniciens);
            }
            case Fin, Annule -> {
                // Everything already downgraded to READ only; ensure baseline visibility exists.
                grantReadOnly(woId, actors.allKnown());
            }
        }
    }

    /**
     * Grants READ permission to newly assigned WorkOrder technicians when the WO is in ExecutionTravaux or later.
     */
    public void syncTechniciensAcl(WorkOrder wo) {
        if (wo == null || wo.getId() == null || wo.getStatut() == null || wo.getStatut() == StatutWO.Creation) {
            return;
        }
        List<Long> techIds = workOrderTechniciensRepository
            .findByWorkOrderId(wo.getId())
            .stream()
            .map(WorkOrderTechniciens::getContactSocieteId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
        grantReadOnly(wo.getId(), resolveContactSocieteMatricules(techIds));
    }

    private void grantWriteAndRead(Long woId, Collection<String> logins) {
        for (String login : logins) {
            aclUtilService.grantOwner(OBJECT_TYPE, woId, login);
        }
    }

    private void grantReadOnly(Long woId, Collection<String> logins) {
        for (String login : logins) {
            aclUtilService.grantToUser(OBJECT_TYPE, woId, login, AclPermission.READ);
        }
    }

    private ActorSubjects resolveActors(WorkOrder wo) {
        ActorSubjects s = new ActorSubjects();
        addNormalized(s.jobCreator, wo.getCreatedBy());
        if (s.jobCreator.isEmpty()) {
            SecurityUtils.getCurrentUserLogin().ifPresent(login -> addNormalized(s.jobCreator, login));
        }

        AffaireAclInfoDTO affaireInfo = fetchAffaireAclInfo(wo.getAffaireId());
        if (affaireInfo != null) {
            addNormalized(s.responsableProjet, affaireInfo.getResponsableProjetUserLogin());
            addNormalized(s.responsableProjet, affaireInfo.getResponsableProjetMatricule());
        }

        addNormalized(s.valideur, wo.getValideurUserLogin());
        addNormalizedAll(s.responsableMission, resolveSingleContactMatricule(wo.getResponsableId()));
        addNormalizedAll(s.valideur, resolveSingleContactMatricule(wo.getValideur()));
        addNormalizedAll(s.coordinateur, resolveSingleContactMatricule(wo.getCoordinateur()));

        Long societeId = affaireInfo != null ? affaireInfo.getSocieteId() : null;
        if (societeId == null && wo.getAffaireId() != null) {
            societeId = fetchSocieteIdFallback(wo.getAffaireId());
        }

        if (societeId != null) {
            addNormalizedAll(s.managerCompany, fetchRoleMatricules(ROLE_MANAGER, societeId));
            addNormalizedAll(s.logistiqueCompany, fetchRoleMatricules(ROLE_LOGISTIQUE, societeId));
            addNormalizedAll(s.directionTechniqueCompany, fetchRoleMatricules(ROLE_DIRECTION, societeId));
            addNormalizedAll(s.achatCompany, fetchRoleMatricules(ROLE_ACHAT, societeId));
        }

        if (affaireInfo != null && affaireInfo.getSocieteIntermediaireIds() != null) {
            for (Long interSocieteId : affaireInfo.getSocieteIntermediaireIds()) {
                if (interSocieteId != null && !interSocieteId.equals(societeId)) {
                    addNormalizedAll(s.managerSocieteIntermediaire, fetchRoleMatricules(ROLE_MANAGER, interSocieteId));
                }
            }
        }

        Set<Long> autreRespIds = new LinkedHashSet<>();
        collectAutreResponsableIds(autreRespIds, wo.getOtExterneId(), true);
        collectAutreResponsableIds(autreRespIds, wo.getBonCommandeId(), false);
        addNormalizedAll(s.autresResponsables, resolveContactSocieteMatricules(autreRespIds));

        Long clientId = wo.getClientId() != null ? wo.getClientId() : (affaireInfo != null ? affaireInfo.getClientId() : null);
        if (clientId != null) {
            addNormalizedAll(s.clientContacts, fetchClientContactLogins(clientId));
        }

        List<Long> techIds = workOrderTechniciensRepository
            .findByWorkOrderId(wo.getId())
            .stream()
            .map(WorkOrderTechniciens::getContactSocieteId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
        addNormalizedAll(s.woTechniciens, resolveContactSocieteMatricules(techIds));

        return s;
    }

    private AffaireAclInfoDTO fetchAffaireAclInfo(Long affaireId) {
        if (affaireId == null) {
            return null;
        }
        try {
            return userContactRestClient.getAffaireAclInfo(affaireId);
        } catch (RuntimeException e) {
            log.warn("Unable to resolve Affaire ACL info for affaireId={}: {}", affaireId, e.getMessage());
            return null;
        }
    }

    private Long fetchSocieteIdFallback(Long affaireId) {
        try {
            return userContactRestClient.getSocieteId(affaireId);
        } catch (RuntimeException e) {
            log.warn("Unable to resolve societeId for affaireId={}: {}", affaireId, e.getMessage());
            return null;
        }
    }

    private List<String> fetchRoleMatricules(String roleCode, Long societeId) {
        try {
            List<String> matricules = userContactRestClient.getMatriculesToGrantPermission(roleCode, societeId);
            return matricules != null ? matricules : Collections.emptyList();
        } catch (RuntimeException e) {
            log.warn("Unable to resolve matricules for role={} societeId={}: {}", roleCode, societeId, e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<String> fetchClientContactLogins(Long clientId) {
        try {
            List<String> logins = userContactRestClient.getClientContactLogins(clientId);
            return logins != null ? logins : Collections.emptyList();
        } catch (RuntimeException e) {
            log.warn("Unable to resolve client contact logins for clientId={}: {}", clientId, e.getMessage());
            return Collections.emptyList();
        }
    }

    private void collectAutreResponsableIds(Set<Long> target, Long sourceId, boolean isOtExterne) {
        if (sourceId == null) {
            return;
        }
        try {
            List<AutreResponsableDTO> list = isOtExterne
                ? financeRestClient.getOtExterneAutresResponsables(sourceId)
                : financeRestClient.getBonCommandeAutresResponsables(sourceId);
            if (list != null) {
                list.stream().map(AutreResponsableDTO::getContactSocieteId).filter(Objects::nonNull).forEach(target::add);
            }
        } catch (RuntimeException e) {
            log.warn(
                "Unable to resolve autres responsables for {} id={}: {}",
                isOtExterne ? "OtExterne" : "BonCommande",
                sourceId,
                e.getMessage()
            );
        }
    }

    private List<String> resolveSingleContactMatricule(Long contactSocieteId) {
        if (contactSocieteId == null) {
            return Collections.emptyList();
        }
        try {
            String matricule = userContactRestClient.getMatriculeByContactSocieteId(contactSocieteId);
            return StringUtils.hasText(matricule) ? List.of(matricule) : Collections.emptyList();
        } catch (RuntimeException e) {
            log.warn("Unable to resolve matricule for contactSocieteId={}: {}", contactSocieteId, e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<String> resolveContactSocieteMatricules(Collection<Long> contactSocieteIds) {
        if (contactSocieteIds == null || contactSocieteIds.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            List<Long> ids = contactSocieteIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
            if (ids.isEmpty()) {
                return Collections.emptyList();
            }
            List<String> matricules = userContactRestClient.getMatriculesByContactSocieteIds(ids);
            return matricules != null ? matricules : Collections.emptyList();
        } catch (RuntimeException e) {
            log.warn("Unable to resolve batch matricules for ids={}: {}", contactSocieteIds, e.getMessage());
            return Collections.emptyList();
        }
    }

    private static void addNormalized(Set<String> target, String login) {
        if (StringUtils.hasText(login)) {
            target.add(login.trim().toLowerCase(Locale.ROOT));
        }
    }

    private static void addNormalizedAll(Set<String> target, Collection<String> logins) {
        if (logins == null) {
            return;
        }
        for (String login : logins) {
            addNormalized(target, login);
        }
    }

    private static class ActorSubjects {

        final Set<String> jobCreator = new LinkedHashSet<>();
        final Set<String> responsableProjet = new LinkedHashSet<>();
        final Set<String> responsableMission = new LinkedHashSet<>();
        final Set<String> valideur = new LinkedHashSet<>();
        final Set<String> coordinateur = new LinkedHashSet<>();
        final Set<String> managerCompany = new LinkedHashSet<>();
        final Set<String> logistiqueCompany = new LinkedHashSet<>();
        final Set<String> directionTechniqueCompany = new LinkedHashSet<>();
        final Set<String> autresResponsables = new LinkedHashSet<>();
        final Set<String> managerSocieteIntermediaire = new LinkedHashSet<>();
        final Set<String> clientContacts = new LinkedHashSet<>();
        final Set<String> woTechniciens = new LinkedHashSet<>();
        final Set<String> achatCompany = new LinkedHashSet<>();

        Set<String> creationAuthors() {
            Set<String> set = new LinkedHashSet<>();
            set.addAll(jobCreator);
            set.addAll(responsableProjet);
            set.addAll(responsableMission);
            set.addAll(valideur);
            set.addAll(coordinateur);
            return set;
        }

        Set<String> valideurAndCoordinateur() {
            Set<String> set = new LinkedHashSet<>();
            set.addAll(valideur);
            set.addAll(coordinateur);
            return set;
        }

        Set<String> baseReadersExcludingDirection() {
            Set<String> set = new LinkedHashSet<>();
            set.addAll(managerCompany);
            set.addAll(logistiqueCompany);
            set.addAll(autresResponsables);
            return set;
        }

        Set<String> baseReaders() {
            Set<String> set = baseReadersExcludingDirection();
            set.addAll(directionTechniqueCompany);
            return set;
        }

        Set<String> allKnown() {
            Set<String> set = new LinkedHashSet<>();
            set.addAll(creationAuthors());
            set.addAll(baseReaders());
            set.addAll(managerSocieteIntermediaire);
            set.addAll(clientContacts);
            set.addAll(woTechniciens);
            set.addAll(achatCompany);
            return set;
        }
    }
}
