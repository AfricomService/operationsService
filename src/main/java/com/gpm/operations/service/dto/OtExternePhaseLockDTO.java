package com.gpm.operations.service.dto;

import com.gpm.operations.domain.enumeration.StatutWO;
import java.io.Serializable;

/**
 * Lock status of a PhaseOt for a given OtExterne (held by an active WorkOrder).
 */
public class OtExternePhaseLockDTO implements Serializable {

    private Long phaseOtId;

    private Long workOrderId;

    private String workOrderIdentifiantUnique;

    private StatutWO workOrderStatut;

    public OtExternePhaseLockDTO() {}

    public OtExternePhaseLockDTO(Long phaseOtId, Long workOrderId, String workOrderIdentifiantUnique, StatutWO workOrderStatut) {
        this.phaseOtId = phaseOtId;
        this.workOrderId = workOrderId;
        this.workOrderIdentifiantUnique = workOrderIdentifiantUnique;
        this.workOrderStatut = workOrderStatut;
    }

    public Long getPhaseOtId() {
        return phaseOtId;
    }

    public void setPhaseOtId(Long phaseOtId) {
        this.phaseOtId = phaseOtId;
    }

    public Long getWorkOrderId() {
        return workOrderId;
    }

    public void setWorkOrderId(Long workOrderId) {
        this.workOrderId = workOrderId;
    }

    public String getWorkOrderIdentifiantUnique() {
        return workOrderIdentifiantUnique;
    }

    public void setWorkOrderIdentifiantUnique(String workOrderIdentifiantUnique) {
        this.workOrderIdentifiantUnique = workOrderIdentifiantUnique;
    }

    public StatutWO getWorkOrderStatut() {
        return workOrderStatut;
    }

    public void setWorkOrderStatut(StatutWO workOrderStatut) {
        this.workOrderStatut = workOrderStatut;
    }
}
