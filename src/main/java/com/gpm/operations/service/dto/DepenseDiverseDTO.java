package com.gpm.operations.service.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.gpm.operations.domain.DepenseDiverse} entity.
 */
public class DepenseDiverseDTO implements Serializable {

    private Long id;

    @NotNull
    private BigDecimal montant;

    private Map<String, Object> motif;

    private Long workOrderId;

    private String statut;

    private ZonedDateTime date;

    @NotNull
    private Long beneficiaireId;

    private ZonedDateTime dateValidation;

    private String commentaire;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public Map<String, Object> getMotif() {
        return motif;
    }

    public void setMotif(Map<String, Object> motif) {
        this.motif = motif;
    }

    public Long getWorkOrderId() {
        return workOrderId;
    }

    public void setWorkOrderId(Long workOrderId) {
        this.workOrderId = workOrderId;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public ZonedDateTime getDate() {
        return date;
    }

    public void setDate(ZonedDateTime date) {
        this.date = date;
    }

    public Long getBeneficiaireId() {
        return beneficiaireId;
    }

    public void setBeneficiaireId(Long beneficiaireId) {
        this.beneficiaireId = beneficiaireId;
    }

    public ZonedDateTime getDateValidation() {
        return dateValidation;
    }

    public void setDateValidation(ZonedDateTime dateValidation) {
        this.dateValidation = dateValidation;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DepenseDiverseDTO)) {
            return false;
        }

        DepenseDiverseDTO depenseDiverseDTO = (DepenseDiverseDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, depenseDiverseDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DepenseDiverseDTO{" +
            "id=" + getId() +
            ", montant=" + getMontant() +
            ", motif='" + getMotif() + "'" +
            ", workOrderId=" + getWorkOrderId() +
            ", statut='" + getStatut() + "'" +
            ", date='" + getDate() + "'" +
            ", beneficiaireId=" + getBeneficiaireId() +
            ", dateValidation='" + getDateValidation() + "'" +
            ", commentaire='" + getCommentaire() + "'" +
            "}";
    }
}
