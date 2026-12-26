package com.gpm.operations.repository;

import com.gpm.operations.domain.WorkOrderPhaseOt;
import com.gpm.operations.domain.enumeration.StatutWO;
import com.gpm.operations.service.dto.OtExternePhaseHistoryDTO;
import com.gpm.operations.service.dto.OtExternePhaseLockDTO;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data SQL repository for the {@link WorkOrderPhaseOt} entity.
 */
@Repository
public interface WorkOrderPhaseOtRepository extends JpaRepository<WorkOrderPhaseOt, Long> {
    List<WorkOrderPhaseOt> findByWorkOrderId(Long workOrderId);

    void deleteByWorkOrderId(Long workOrderId);

    /**
     * PhaseOt ids already locked by another WorkOrder on the same OtExterne.
     * A PhaseOt becomes unavailable only once its WorkOrder leaves Creation (and is not Annule),
     * unless it has been replanified (replanifiee = true).
     */
    @Query(
        "select distinct wpo.phaseOtId from WorkOrderPhaseOt wpo, WorkOrder wo " +
        "where wpo.workOrderId = wo.id " +
        "and wpo.otExterneId = :otExterneId " +
        "and wpo.replanifiee = false " +
        "and wo.statut not in (:excludedStatuts) " +
        "and wpo.workOrderId <> :excludeWorkOrderId"
    )
    List<Long> findUsedPhaseOtIds(
        @Param("otExterneId") Long otExterneId,
        @Param("excludedStatuts") Collection<StatutWO> excludedStatuts,
        @Param("excludeWorkOrderId") Long excludeWorkOrderId
    );

    /**
     * Detailed conflict check returning [phaseOtId, conflictingWorkOrderId, conflictingIdentifiantUnique].
     */
    @Query(
        "select wpo.phaseOtId, wo.id, wo.identifiantUnique from WorkOrderPhaseOt wpo, WorkOrder wo " +
        "where wpo.workOrderId = wo.id " +
        "and wpo.otExterneId = :otExterneId " +
        "and wpo.replanifiee = false " +
        "and wpo.phaseOtId in (:phaseOtIds) " +
        "and wo.statut not in (:excludedStatuts) " +
        "and wpo.workOrderId <> :excludeWorkOrderId"
    )
    List<Object[]> findLockedPhaseConflicts(
        @Param("otExterneId") Long otExterneId,
        @Param("phaseOtIds") Collection<Long> phaseOtIds,
        @Param("excludedStatuts") Collection<StatutWO> excludedStatuts,
        @Param("excludeWorkOrderId") Long excludeWorkOrderId
    );

    /**
     * Active locks per PhaseOt on a given OtExterne (for display & replanning on the OtExterne screen).
     */
    @Query(
        "select new com.gpm.operations.service.dto.OtExternePhaseLockDTO(" +
        "wpo.phaseOtId, wo.id, wo.identifiantUnique, wo.statut) " +
        "from WorkOrderPhaseOt wpo, WorkOrder wo " +
        "where wpo.workOrderId = wo.id " +
        "and wpo.otExterneId = :otExterneId " +
        "and wpo.replanifiee = false " +
        "and wo.statut not in (:excludedStatuts)"
    )
    List<OtExternePhaseLockDTO> findActivePhaseLocksByOtExterneId(
        @Param("otExterneId") Long otExterneId,
        @Param("excludedStatuts") Collection<StatutWO> excludedStatuts
    );

    /**
     * Locking WorkOrderPhaseOt links for a given (otExterneId, phaseOtId) to mark as replanified.
     */
    @Query(
        "select wpo from WorkOrderPhaseOt wpo, WorkOrder wo " +
        "where wpo.workOrderId = wo.id " +
        "and wpo.otExterneId = :otExterneId " +
        "and wpo.phaseOtId = :phaseOtId " +
        "and wpo.replanifiee = false " +
        "and wo.statut not in (:excludedStatuts)"
    )
    List<WorkOrderPhaseOt> findActiveLinksToReplan(
        @Param("otExterneId") Long otExterneId,
        @Param("phaseOtId") Long phaseOtId,
        @Param("excludedStatuts") Collection<StatutWO> excludedStatuts
    );

    /**
     * Full assignment history for all PhaseOts on an OtExterne (active, completed, or replanified; excludes drafts still in Creation).
     */
    @Query(
        "select new com.gpm.operations.service.dto.OtExternePhaseHistoryDTO(" +
        "wpo.id, wpo.phaseOtId, wo.id, wo.identifiantUnique, wo.statut, wpo.replanifiee, " +
        "coalesce(wpo.dateAffectation, wo.createdAt), wpo.dateReplanification) " +
        "from WorkOrderPhaseOt wpo, WorkOrder wo " +
        "where wpo.workOrderId = wo.id " +
        "and wpo.otExterneId = :otExterneId " +
        "and wo.statut <> :creationStatut " +
        "and (wo.statut <> :annuleStatut or wpo.replanifiee = true) " +
        "order by coalesce(wpo.dateAffectation, wo.createdAt) desc, wpo.id desc"
    )
    List<OtExternePhaseHistoryDTO> findPhaseHistoryByOtExterneId(
        @Param("otExterneId") Long otExterneId,
        @Param("creationStatut") StatutWO creationStatut,
        @Param("annuleStatut") StatutWO annuleStatut
    );
}
