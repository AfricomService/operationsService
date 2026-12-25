package com.gpm.operations.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import javax.persistence.*;
import javax.validation.constraints.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import java.util.Map;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;

/**
 * A DepenseDiverse.
 */
@Entity
@Table(name = "depense_diverse")
@TypeDef(name = "jsonb", typeClass = JsonBinaryType.class)
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class DepenseDiverse implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "montant", precision = 21, scale = 2, nullable = false)
    private BigDecimal montant;

    @Type(type = "jsonb")
    @Column(columnDefinition = "jsonb", name = "motif")
    private Map<String, Object> motif;

    @Column(name = "work_order_id")
    private Long workOrderId;

    @Column(name = "statut")
    private String statut;

    @Column(name = "date")
    private ZonedDateTime date;

    @NotNull
    @Column(name = "beneficiaire_id", nullable = false)
    private Long beneficiaireId;

    @Column(name = "date_validation")
    private ZonedDateTime dateValidation;

    @Column(name = "commentaire")
    private String commentaire;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public DepenseDiverse id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getMontant() {
        return this.montant;
    }

    public DepenseDiverse montant(BigDecimal montant) {
        this.setMontant(montant);
        return this;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public Map<String, Object> getMotif() {
        return this.motif;
    }

    public DepenseDiverse motif(Map<String, Object> motif) {
        this.setMotif(motif);
        return this;
    }

    public void setMotif(Map<String, Object> motif) {
        this.motif = motif;
    }

    public Long getWorkOrderId() {
        return this.workOrderId;
    }

    public DepenseDiverse workOrderId(Long workOrderId) {
        this.setWorkOrderId(workOrderId);
        return this;
    }

    public void setWorkOrderId(Long workOrderId) {
        this.workOrderId = workOrderId;
    }

    public String getStatut() {
        return this.statut;
    }

    public DepenseDiverse statut(String statut) {
        this.setStatut(statut);
        return this;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public ZonedDateTime getDate() {
        return this.date;
    }

    public DepenseDiverse date(ZonedDateTime date) {
        this.setDate(date);
        return this;
    }

    public void setDate(ZonedDateTime date) {
        this.date = date;
    }

    public Long getBeneficiaireId() {
        return this.beneficiaireId;
    }

    public DepenseDiverse beneficiaireId(Long beneficiaireId) {
        this.setBeneficiaireId(beneficiaireId);
        return this;
    }

    public void setBeneficiaireId(Long beneficiaireId) {
        this.beneficiaireId = beneficiaireId;
    }

    public ZonedDateTime getDateValidation() {
        return this.dateValidation;
    }

    public DepenseDiverse dateValidation(ZonedDateTime dateValidation) {
        this.setDateValidation(dateValidation);
        return this;
    }

    public void setDateValidation(ZonedDateTime dateValidation) {
        this.dateValidation = dateValidation;
    }

    public String getCommentaire() {
        return this.commentaire;
    }

    public DepenseDiverse commentaire(String commentaire) {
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
        if (!(o instanceof DepenseDiverse)) {
            return false;
        }
        return id != null && id.equals(((DepenseDiverse) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DepenseDiverse{" +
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
