package com.gpm.operations.service.dto;

import java.io.Serializable;
import java.util.List;

/**
 * Request payload to replace the PhaseOts assigned to a WorkOrder.
 */
public class WorkOrderPhaseOtReplaceDTO implements Serializable {

    private Long otExterneId;

    private List<Long> phaseOtIds;

    public Long getOtExterneId() {
        return otExterneId;
    }

    public void setOtExterneId(Long otExterneId) {
        this.otExterneId = otExterneId;
    }

    public List<Long> getPhaseOtIds() {
        return phaseOtIds;
    }

    public void setPhaseOtIds(List<Long> phaseOtIds) {
        this.phaseOtIds = phaseOtIds;
    }
}
