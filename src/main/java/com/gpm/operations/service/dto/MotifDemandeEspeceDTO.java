package com.gpm.operations.service.dto;

import java.io.Serializable;
import java.util.Objects;
import javax.validation.constraints.*;

/**
 * A DTO for the {@link com.gpm.operations.domain.MotifDemandeEspece} entity.
 */
public class MotifDemandeEspeceDTO implements Serializable {

    private Long id;

    @NotNull
    private String nom;

    private String description;

    private String category;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MotifDemandeEspeceDTO)) {
            return false;
        }

        MotifDemandeEspeceDTO motifDemandeEspeceDTO = (MotifDemandeEspeceDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, motifDemandeEspeceDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MotifDemandeEspeceDTO{" +
            "id=" + getId() +
            ", nom='" + getNom() + "'" +
            ", description='" + getDescription() + "'" +
            ", category='" + getCategory() + "'" +
            "}";
    }
}
