package com.gpm.operations.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import java.time.ZonedDateTime;
import java.util.Map;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;

/**
 * A DemandeEspece.
 */
@Entity
@Table(name = "demande_espece")
@TypeDef(name = "jsonb", typeClass = JsonBinaryType.class)
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class DemandeEspece implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @Column(name = "montant", precision = 21, scale = 3)
    private BigDecimal montant;

    @Type(type = "jsonb")
    @Column(columnDefinition = "jsonb", name = "motif")
    private Map<String, Object> motif;

    @NotNull
    @Column(name = "beneficiaire_id", nullable = false)
    private Long beneficiaireId;

    @NotNull
    @Column(name = "work_order_id", nullable = false)
    private Long workOrderId;

    @Column(name = "statut")
    private String statut;

    @Column(name = "date")
    private ZonedDateTime date;

    @Column(name = "date_validation")
    private ZonedDateTime dateValidation;

    @Column(name = "commentaire")
    private String commentaire;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DemandeEspece id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getMontant() {
        return this.montant;
    }

    public DemandeEspece montant(BigDecimal montant) {
        this.setMontant(montant);
        return this;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public Map<String, Object> getMotif() {
        return this.motif;
    }

    public DemandeEspece motif(Map<String, Object> motif) {
        this.setMotif(motif);
        return this;
    }

    public void setMotif(Map<String, Object> motif) {
        this.motif = motif;
    }

    public Long getBeneficiaireId() {
        return this.beneficiaireId;
    }

    public DemandeEspece beneficiaireId(Long beneficiaireId) {
        this.setBeneficiaireId(beneficiaireId);
        return this;
    }

    public void setBeneficiaireId(Long beneficiaireId) {
        this.beneficiaireId = beneficiaireId;
    }

    public Long getWorkOrderId() {
        return this.workOrderId;
    }

    public DemandeEspece workOrderId(Long workOrderId) {
        this.setWorkOrderId(workOrderId);
        return this;
    }

    public void setWorkOrderId(Long workOrderId) {
        this.workOrderId = workOrderId;
    }

    public String getStatut() {
        return this.statut;
    }

    public DemandeEspece statut(String statut) {
        this.setStatut(statut);
        return this;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public ZonedDateTime getDate() {
        return this.date;
    }

    public DemandeEspece date(ZonedDateTime date) {
        this.setDate(date);
        return this;
    }

    public void setDate(ZonedDateTime date) {
        this.date = date;
    }

    public ZonedDateTime getDateValidation() {
        return this.dateValidation;
    }

    public DemandeEspece dateValidation(ZonedDateTime dateValidation) {
        this.setDateValidation(dateValidation);
        return this;
    }

    public void setDateValidation(ZonedDateTime dateValidation) {
        this.dateValidation = dateValidation;
    }

    public String getCommentaire() {
        return this.commentaire;
    }

    public DemandeEspece commentaire(String commentaire) {
        this.setCommentaire(commentaire);
        return this;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DemandeEspece)) {
            return false;
        }
        return id != null && id.equals(((DemandeEspece) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DemandeEspece{" +
            "id=" + getId() +
            ", montant=" + getMontant() +
            ", motif='" + getMotif() + "'" +
            ", beneficiaireId=" + getBeneficiaireId() +
            ", workOrderId=" + getWorkOrderId() +
            ", statut='" + getStatut() + "'" +
            ", date='" + getDate() + "'" +
            ", dateValidation='" + getDateValidation() + "'" +
            ", commentaire='" + getCommentaire() + "'" +
            "}";
    }
}
