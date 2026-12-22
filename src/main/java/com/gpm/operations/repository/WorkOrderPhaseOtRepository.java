package com.gpm.operations.repository;

import com.gpm.operations.domain.WorkOrderPhaseOt;
import com.gpm.operations.domain.enumeration.StatutWO;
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
     * A PhaseOt becomes unavailable only once its WorkOrder leaves Creation (and is not Annule).
     */
    @Query(
        "select distinct wpo.phaseOtId from WorkOrderPhaseOt wpo, WorkOrder wo " +
        "where wpo.workOrderId = wo.id " +
        "and wpo.otExterneId = :otExterneId " +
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
}
