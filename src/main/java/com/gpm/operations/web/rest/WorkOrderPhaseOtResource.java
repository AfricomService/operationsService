package com.gpm.operations.web.rest;

import com.gpm.operations.service.WorkOrderPhaseOtService;
import com.gpm.operations.service.dto.WorkOrderPhaseOtDTO;
import com.gpm.operations.service.dto.WorkOrderPhaseOtReplaceDTO;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
}
