package com.gpm.operations.web.rest;

import com.gpm.operations.service.WorkOrderPhaseOtService;
import com.gpm.operations.service.dto.OtExternePhaseHistoryDTO;
import com.gpm.operations.service.dto.OtExternePhaseLockDTO;
import com.gpm.operations.service.dto.WorkOrderPhaseOtDTO;
import com.gpm.operations.service.dto.WorkOrderPhaseOtReplaceDTO;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for managing {@link com.gpm.operations.domain.WorkOrderPhaseOt}.
 */
@RestController
@RequestMapping("/api")
public class WorkOrderPhaseOtResource {

    private final Logger log = LoggerFactory.getLogger(WorkOrderPhaseOtResource.class);

    private final WorkOrderPhaseOtService workOrderPhaseOtService;

    public WorkOrderPhaseOtResource(WorkOrderPhaseOtService workOrderPhaseOtService) {
        this.workOrderPhaseOtService = workOrderPhaseOtService;
    }

    /**
     * {@code GET /work-order-phase-ots/by-work-order/:workOrderId} : get all PhaseOts linked to a WorkOrder.
     */
    @GetMapping("/work-order-phase-ots/by-work-order/{workOrderId}")
    public List<WorkOrderPhaseOtDTO> getPhaseOtsByWorkOrder(@PathVariable Long workOrderId) {
        log.debug("REST request to get WorkOrderPhaseOts by workOrder : {}", workOrderId);
        return workOrderPhaseOtService.findByWorkOrderId(workOrderId);
    }

    /**
     * {@code GET /work-order-phase-ots/used-phase-ids} : get phaseOtIds already locked by other active WorkOrders for an OtExterne.
     */
    @GetMapping("/work-order-phase-ots/used-phase-ids")
    public List<Long> getUsedPhaseOtIds(
        @RequestParam Long otExterneId,
        @RequestParam(required = false) Long excludeWorkOrderId
    ) {
        log.debug("REST request to get used phaseOtIds for otExterne : {}, excludeWorkOrderId : {}", otExterneId, excludeWorkOrderId);
        return workOrderPhaseOtService.findUsedPhaseOtIds(otExterneId, excludeWorkOrderId);
    }

    /**
     * {@code PUT /work-order-phase-ots/by-work-order/:workOrderId} : replace all PhaseOts linked to a WorkOrder.
     */
    @PutMapping("/work-order-phase-ots/by-work-order/{workOrderId}")
    public List<WorkOrderPhaseOtDTO> replacePhaseOtsForWorkOrder(
        @PathVariable Long workOrderId,
        @RequestBody WorkOrderPhaseOtReplaceDTO request
    ) {
        log.debug("REST request to replace WorkOrderPhaseOts for workOrder : {}", workOrderId);
        return workOrderPhaseOtService.replaceForWorkOrder(workOrderId, request.getOtExterneId(), request.getPhaseOtIds());
    }

    /**
     * {@code GET /work-order-phase-ots/by-ot-externe/:otExterneId/locks} : get active PhaseOt locks for an OtExterne.
     */
    @GetMapping("/work-order-phase-ots/by-ot-externe/{otExterneId}/locks")
    public List<OtExternePhaseLockDTO> getPhaseLocksByOtExterne(@PathVariable Long otExterneId) {
        log.debug("REST request to get PhaseOt locks for otExterne : {}", otExterneId);
        return workOrderPhaseOtService.findPhaseLocksByOtExterne(otExterneId);
    }

    /**
     * {@code GET /work-order-phase-ots/by-ot-externe/:otExterneId/history} : get assignment history per PhaseOt for an OtExterne.
     */
    @GetMapping("/work-order-phase-ots/by-ot-externe/{otExterneId}/history")
    public List<OtExternePhaseHistoryDTO> getPhaseHistoryByOtExterne(@PathVariable Long otExterneId) {
        log.debug("REST request to get PhaseOt history for otExterne : {}", otExterneId);
        return workOrderPhaseOtService.findPhaseHistoryByOtExterne(otExterneId);
    }

    /**
     * {@code POST /work-order-phase-ots/replanifier} : mark active lock(s) on (otExterneId, phaseOtId) as replanifiee = true.
     */
    @PostMapping("/work-order-phase-ots/replanifier")
    public ResponseEntity<Void> replanifierPhase(@RequestParam Long otExterneId, @RequestParam Long phaseOtId) {
        log.debug("REST request to replanifier PhaseOt {} on OtExterne {}", phaseOtId, otExterneId);
        workOrderPhaseOtService.replanifierPhase(otExterneId, phaseOtId);
        return ResponseEntity.noContent().build();
    }
}
