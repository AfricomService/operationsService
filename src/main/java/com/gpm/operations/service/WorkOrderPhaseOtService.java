package com.gpm.operations.service;

import com.gpm.operations.client.FinanceRestClient;
import com.gpm.operations.domain.WorkOrder;
import com.gpm.operations.domain.WorkOrderPhaseOt;
import com.gpm.operations.domain.enumeration.StatutWO;
import com.gpm.operations.repository.WorkOrderPhaseOtRepository;
import com.gpm.operations.repository.WorkOrderRepository;
import com.gpm.operations.security.AuthoritiesConstants;
import com.gpm.operations.security.SecurityUtils;
import com.gpm.operations.service.dto.OtExternePhaseHistoryDTO;
import com.gpm.operations.service.dto.OtExternePhaseLockDTO;
import com.gpm.operations.service.dto.WorkOrderPhaseOtDTO;
import com.gpm.operations.service.mapper.WorkOrderPhaseOtMapper;
import com.gpm.operations.web.rest.errors.BadRequestAlertException;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link WorkOrderPhaseOt}.
 */
@Service
@Transactional
public class WorkOrderPhaseOtService {

    private static final String ENTITY_NAME = "operationsServiceWorkOrderPhaseOt";
    private static final Set<StatutWO> NON_LOCKING_STATUTS = EnumSet.of(StatutWO.Creation, StatutWO.Annule);

    private final Logger log = LoggerFactory.getLogger(WorkOrderPhaseOtService.class);

    private final WorkOrderPhaseOtRepository workOrderPhaseOtRepository;

    private final WorkOrderPhaseOtMapper workOrderPhaseOtMapper;

    private final WorkOrderRepository workOrderRepository;

    private final WorkOrderAclService workOrderAclService;

    private final FinanceRestClient financeRestClient;

    public WorkOrderPhaseOtService(
        WorkOrderPhaseOtRepository workOrderPhaseOtRepository,
        WorkOrderPhaseOtMapper workOrderPhaseOtMapper,
        WorkOrderRepository workOrderRepository,
        WorkOrderAclService workOrderAclService,
        FinanceRestClient financeRestClient
    ) {
        this.workOrderPhaseOtRepository = workOrderPhaseOtRepository;
        this.workOrderPhaseOtMapper = workOrderPhaseOtMapper;
        this.workOrderRepository = workOrderRepository;
        this.workOrderAclService = workOrderAclService;
        this.financeRestClient = financeRestClient;
    }

    /**
     * Get all WorkOrderPhaseOt links for a given WorkOrder.
     */
    @Transactional(readOnly = true)
    public List<WorkOrderPhaseOtDTO> findByWorkOrderId(Long workOrderId) {
        log.debug("Request to get WorkOrderPhaseOts by workOrder : {}", workOrderId);
        workOrderAclService.assertRead(workOrderId);
        return workOrderPhaseOtRepository
            .findByWorkOrderId(workOrderId)
            .stream()
            .map(workOrderPhaseOtMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Return phaseOtIds locked by another WorkOrder (statut != Creation and != Annule, replanifiee = false) on the given OtExterne.
     */
    @Transactional(readOnly = true)
    public List<Long> findUsedPhaseOtIds(Long otExterneId, Long excludeWorkOrderId) {
        log.debug("Request to get locked phaseOtIds for otExterne : {}, excludeWorkOrderId : {}", otExterneId, excludeWorkOrderId);
        if (otExterneId == null) {
            return List.of();
        }
        long excludeId = excludeWorkOrderId != null ? excludeWorkOrderId : -1L;
        return workOrderPhaseOtRepository.findUsedPhaseOtIds(otExterneId, NON_LOCKING_STATUTS, excludeId);
    }

    /**
     * Return active locks (which active WorkOrder currently holds each PhaseOt) for a given OtExterne.
     */
    @Transactional(readOnly = true)
    public List<OtExternePhaseLockDTO> findPhaseLocksByOtExterne(Long otExterneId) {
        log.debug("Request to get phase locks for otExterne : {}", otExterneId);
        if (otExterneId == null) {
            return List.of();
        }
        return workOrderPhaseOtRepository.findActivePhaseLocksByOtExterneId(otExterneId, NON_LOCKING_STATUTS);
    }

    /**
     * Return assignment history (WorkOrders + dates) per PhaseOt for a given OtExterne.
     */
    @Transactional(readOnly = true)
    public List<OtExternePhaseHistoryDTO> findPhaseHistoryByOtExterne(Long otExterneId) {
        log.debug("Request to get phase history for otExterne : {}", otExterneId);
        if (otExterneId == null) {
            return List.of();
        }
        return workOrderPhaseOtRepository.findPhaseHistoryByOtExterneId(otExterneId, StatutWO.Creation, StatutWO.Annule);
    }

    /**
     * Mark the active WorkOrderPhaseOt lock(s) on (otExterneId, phaseOtId) as replanifiee = true
     * so the PhaseOt becomes available again for another WorkOrder, while keeping history on the previous WorkOrder.
     */
    public void replanifierPhase(Long otExterneId, Long phaseOtId) {
        log.debug("Request to replanifier PhaseOt {} on OtExterne {}", phaseOtId, otExterneId);
        if (otExterneId == null || phaseOtId == null) {
            throw new BadRequestAlertException("OT externe et phase OT sont obligatoires.", ENTITY_NAME, "invalidparams");
        }

        assertCanModifyOtExterne(otExterneId);

        List<WorkOrderPhaseOt> lockingLinks = workOrderPhaseOtRepository.findActiveLinksToReplan(
            otExterneId,
            phaseOtId,
            NON_LOCKING_STATUTS
        );
        if (lockingLinks.isEmpty()) {
            throw new BadRequestAlertException(
                "Cette phase OT n'est actuellement verrouillée par aucun work order actif.",
                ENTITY_NAME,
                "nopendinglock"
            );
        }

        ZonedDateTime now = ZonedDateTime.now();
        for (WorkOrderPhaseOt link : lockingLinks) {
            link.setReplanifiee(Boolean.TRUE);
            link.setDateReplanification(now);
        }
        workOrderPhaseOtRepository.saveAll(lockingLinks);
    }

    /**
     * Stamp dateAffectation when a WorkOrder leaves Creation into an active status.
     */
    public void markAffectationDatesOnActivation(Long workOrderId) {
        if (workOrderId == null) {
            return;
        }
        List<WorkOrderPhaseOt> links = workOrderPhaseOtRepository
            .findByWorkOrderId(workOrderId)
            .stream()
            .filter(link -> !Boolean.TRUE.equals(link.getReplanifiee()))
            .collect(Collectors.toList());
        if (links.isEmpty()) {
            return;
        }
        ZonedDateTime now = ZonedDateTime.now();
        for (WorkOrderPhaseOt link : links) {
            link.setDateAffectation(now);
        }
        workOrderPhaseOtRepository.saveAll(links);
    }

    /**
     * Replace all PhaseOt links for a WorkOrder while preserving replanifiee / dates on existing links.
     */
    public List<WorkOrderPhaseOtDTO> replaceForWorkOrder(Long workOrderId, Long otExterneId, List<Long> phaseOtIds) {
        log.debug("Request to replace WorkOrderPhaseOts for workOrder : {}, otExterne : {}, phases : {}", workOrderId, otExterneId, phaseOtIds);
        workOrderAclService.assertWrite(workOrderId);

        WorkOrder workOrder = workOrderRepository
            .findById(workOrderId)
            .orElseThrow(() -> new BadRequestAlertException("Work order introuvable", ENTITY_NAME, "idnotfound"));

        Long effectiveOtExterneId = otExterneId != null ? otExterneId : workOrder.getOtExterneId();
        List<Long> distinctPhaseIds = phaseOtIds == null
            ? Collections.emptyList()
            : phaseOtIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());

        Map<Long, WorkOrderPhaseOt> existingByPhaseId = new HashMap<>();
        if (effectiveOtExterneId != null) {
            for (WorkOrderPhaseOt existing : workOrderPhaseOtRepository.findByWorkOrderId(workOrderId)) {
                if (effectiveOtExterneId.equals(existing.getOtExterneId()) && existing.getPhaseOtId() != null) {
                    existingByPhaseId.putIfAbsent(existing.getPhaseOtId(), existing);
                }
            }
        }

        workOrderPhaseOtRepository.deleteByWorkOrderId(workOrderId);
        workOrderPhaseOtRepository.flush();

        if (effectiveOtExterneId == null || distinctPhaseIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> activePhaseIdsToCheck = distinctPhaseIds
            .stream()
            .filter(id -> {
                WorkOrderPhaseOt prev = existingByPhaseId.get(id);
                return prev == null || !Boolean.TRUE.equals(prev.getReplanifiee());
            })
            .collect(Collectors.toList());

        if (!activePhaseIdsToCheck.isEmpty()) {
            assertPhasesAvailable(effectiveOtExterneId, activePhaseIdsToCheck, workOrderId);
        }

        ZonedDateTime now = ZonedDateTime.now();
        List<WorkOrderPhaseOt> entities = distinctPhaseIds
            .stream()
            .map(phaseId -> {
                WorkOrderPhaseOt prev = existingByPhaseId.get(phaseId);
                boolean replanifiee = prev != null && Boolean.TRUE.equals(prev.getReplanifiee());
                ZonedDateTime dateAffectation = prev != null && prev.getDateAffectation() != null ? prev.getDateAffectation() : now;
                ZonedDateTime dateReplanification = replanifiee ? prev.getDateReplanification() : null;
                return new WorkOrderPhaseOt()
                    .workOrderId(workOrderId)
                    .otExterneId(effectiveOtExterneId)
                    .phaseOtId(phaseId)
                    .replanifiee(replanifiee)
                    .dateAffectation(dateAffectation)
                    .dateReplanification(dateReplanification);
            })
            .collect(Collectors.toCollection(LinkedList::new));

        return workOrderPhaseOtRepository
            .saveAll(entities)
            .stream()
            .map(workOrderPhaseOtMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Validate before a WorkOrder transitions out of Creation (or is reactivated) that its non-replanified PhaseOts
     * are not already locked by another active WorkOrder on the same OtExterne.
     */
    @Transactional(readOnly = true)
    public void assertWorkOrderPhasesAvailableForActivation(WorkOrder workOrder) {
        if (workOrder == null || workOrder.getId() == null || workOrder.getOtExterneId() == null) {
            return;
        }
        List<Long> assignedPhaseIds = workOrderPhaseOtRepository
            .findByWorkOrderId(workOrder.getId())
            .stream()
            .filter(link -> !Boolean.TRUE.equals(link.getReplanifiee()))
            .map(WorkOrderPhaseOt::getPhaseOtId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());

        if (assignedPhaseIds.isEmpty()) {
            return;
        }
        assertPhasesAvailable(workOrder.getOtExterneId(), assignedPhaseIds, workOrder.getId());
    }

    private void assertCanModifyOtExterne(Long otExterneId) {
        if (SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN)) {
            return;
        }
        Boolean canWrite;
        try {
            canWrite = financeRestClient.canWriteOtExterne(otExterneId);
        } catch (Exception e) {
            log.warn("Impossible de vérifier les droits d'écriture sur l'OT externe {}", otExterneId, e);
            throw new AccessDeniedException("Vous n'avez pas les droits pour modifier cet OT externe.");
        }
        if (!Boolean.TRUE.equals(canWrite)) {
            throw new AccessDeniedException("Vous n'avez pas les droits pour modifier cet OT externe.");
        }
    }

    private void assertPhasesAvailable(Long otExterneId, List<Long> phaseOtIds, Long excludeWorkOrderId) {
        long excludeId = excludeWorkOrderId != null ? excludeWorkOrderId : -1L;
        List<Object[]> conflicts = workOrderPhaseOtRepository.findLockedPhaseConflicts(
            otExterneId,
            phaseOtIds,
            NON_LOCKING_STATUTS,
            excludeId
        );
        if (!conflicts.isEmpty()) {
            String message = conflicts
                .stream()
                .map(row -> {
                    Long phaseId = (Long) row[0];
                    Long woId = (Long) row[1];
                    String woRef = (String) row[2];
                    String woLabel = woRef != null ? woRef : ("#" + woId);
                    return "La phase OT #" + phaseId + " est déjà affectée au work order " + woLabel + ".";
                })
                .collect(Collectors.joining("\n"));
            throw new BadRequestAlertException(message, ENTITY_NAME, "phaseotindisponible");
        }
    }
}
