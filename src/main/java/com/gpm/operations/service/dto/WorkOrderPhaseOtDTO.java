package com.gpm.operations.service.dto;

import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * A DTO for the {@link com.gpm.operations.domain.WorkOrderPhaseOt} entity.
 */
public class WorkOrderPhaseOtDTO implements Serializable {

    private Long id;

    private Long workOrderId;

    private Long otExterneId;

    private Long phaseOtId;

    private Boolean replanifiee;

    private ZonedDateTime dateAffectation;

    private ZonedDateTime dateReplanification;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getWorkOrderId() {
        return workOrderId;
    }

    public void setWorkOrderId(Long workOrderId) {
        this.workOrderId = workOrderId;
    }

    public Long getOtExterneId() {
        return otExterneId;
    }

    public void setOtExterneId(Long otExterneId) {
        this.otExterneId = otExterneId;
    }

    public Long getPhaseOtId() {
        return phaseOtId;
    }

    public void setPhaseOtId(Long phaseOtId) {
        this.phaseOtId = phaseOtId;
    }

    public Boolean getReplanifiee() {
        return replanifiee;
    }

    public void setReplanifiee(Boolean replanifiee) {
        this.replanifiee = replanifiee;
    }

    public ZonedDateTime getDateAffectation() {
        return dateAffectation;
    }

    public void setDateAffectation(ZonedDateTime dateAffectation) {
        this.dateAffectation = dateAffectation;
    }

    public ZonedDateTime getDateReplanification() {
        return dateReplanification;
    }

    public void setDateReplanification(ZonedDateTime dateReplanification) {
        this.dateReplanification = dateReplanification;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WorkOrderPhaseOtDTO)) {
            return false;
        }
        WorkOrderPhaseOtDTO that = (WorkOrderPhaseOtDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public String toString() {
        return (
            "WorkOrderPhaseOtDTO{" +
            "id=" +
            getId() +
            ", workOrderId=" +
            getWorkOrderId() +
            ", otExterneId=" +
            getOtExterneId() +
            ", phaseOtId=" +
            getPhaseOtId() +
            ", replanifiee=" +
            getReplanifiee() +
            ", dateAffectation=" +
            getDateAffectation() +
            ", dateReplanification=" +
            getDateReplanification() +
            "}"
        );
    }
}
