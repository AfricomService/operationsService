package com.gpm.operations.service.dto;

import com.gpm.operations.domain.enumeration.StatutWO;
import java.io.Serializable;
import java.time.ZonedDateTime;

/**
 * Historical assignment of a PhaseOt to a WorkOrder (active, completed, or replanified).
 */
public class OtExternePhaseHistoryDTO implements Serializable {

    private Long id;

    private Long phaseOtId;

    private Long workOrderId;

    private String workOrderIdentifiantUnique;

    private StatutWO workOrderStatut;

    private Boolean replanifiee;

    private ZonedDateTime dateAffectation;

    private ZonedDateTime dateReplanification;

    public OtExternePhaseHistoryDTO() {}

    public OtExternePhaseHistoryDTO(
        Long id,
        Long phaseOtId,
        Long workOrderId,
        String workOrderIdentifiantUnique,
        StatutWO workOrderStatut,
        Boolean replanifiee,
        ZonedDateTime dateAffectation,
        ZonedDateTime dateReplanification
    ) {
        this.id = id;
        this.phaseOtId = phaseOtId;
        this.workOrderId = workOrderId;
        this.workOrderIdentifiantUnique = workOrderIdentifiantUnique;
        this.workOrderStatut = workOrderStatut;
        this.replanifiee = replanifiee;
        this.dateAffectation = dateAffectation;
        this.dateReplanification = dateReplanification;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}
