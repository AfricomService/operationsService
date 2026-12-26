package com.gpm.operations.domain;

import java.io.Serializable;
import java.time.ZonedDateTime;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Intermediate entity linking a {@link WorkOrder} to selected PhaseOts of its OtExterne.
 */
@Entity
@Table(name = "work_order_phase_ot")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class WorkOrderPhaseOt implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "work_order_id", nullable = false)
    private Long workOrderId;

    @NotNull
    @Column(name = "ot_externe_id", nullable = false)
    private Long otExterneId;

    @NotNull
    @Column(name = "phase_ot_id", nullable = false)
    private Long phaseOtId;

    @NotNull
    @Column(name = "replanifiee", nullable = false)
    private Boolean replanifiee = Boolean.FALSE;

    @Column(name = "date_affectation")
    private ZonedDateTime dateAffectation;

    @Column(name = "date_replanification")
    private ZonedDateTime dateReplanification;

    public Long getId() {
        return this.id;
    }

    public WorkOrderPhaseOt id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getWorkOrderId() {
        return this.workOrderId;
    }

    public WorkOrderPhaseOt workOrderId(Long workOrderId) {
        this.setWorkOrderId(workOrderId);
        return this;
    }

    public void setWorkOrderId(Long workOrderId) {
        this.workOrderId = workOrderId;
    }

    public Long getOtExterneId() {
        return this.otExterneId;
    }

    public WorkOrderPhaseOt otExterneId(Long otExterneId) {
        this.setOtExterneId(otExterneId);
        return this;
    }

    public void setOtExterneId(Long otExterneId) {
        this.otExterneId = otExterneId;
    }

    public Long getPhaseOtId() {
        return this.phaseOtId;
    }

    public WorkOrderPhaseOt phaseOtId(Long phaseOtId) {
        this.setPhaseOtId(phaseOtId);
        return this;
    }

    public void setPhaseOtId(Long phaseOtId) {
        this.phaseOtId = phaseOtId;
    }

    public Boolean getReplanifiee() {
        return this.replanifiee;
    }

    public WorkOrderPhaseOt replanifiee(Boolean replanifiee) {
        this.setReplanifiee(replanifiee);
        return this;
    }

    public void setReplanifiee(Boolean replanifiee) {
        this.replanifiee = replanifiee != null ? replanifiee : Boolean.FALSE;
    }

    public ZonedDateTime getDateAffectation() {
        return this.dateAffectation;
    }

    public WorkOrderPhaseOt dateAffectation(ZonedDateTime dateAffectation) {
        this.setDateAffectation(dateAffectation);
        return this;
    }

    public void setDateAffectation(ZonedDateTime dateAffectation) {
        this.dateAffectation = dateAffectation;
    }

    public ZonedDateTime getDateReplanification() {
        return this.dateReplanification;
    }

    public WorkOrderPhaseOt dateReplanification(ZonedDateTime dateReplanification) {
        this.setDateReplanification(dateReplanification);
        return this;
    }

    public void setDateReplanification(ZonedDateTime dateReplanification) {
        this.dateReplanification = dateReplanification;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof WorkOrderPhaseOt)) {
            return false;
        }
        return id != null && id.equals(((WorkOrderPhaseOt) o).id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return (
            "WorkOrderPhaseOt{" +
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
