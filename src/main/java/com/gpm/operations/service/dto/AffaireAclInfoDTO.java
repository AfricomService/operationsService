package com.gpm.operations.service.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Projection returned by projectService containing Affaire ACL resolution data.
 */
public class AffaireAclInfoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long societeId;
    private List<Long> societeIntermediaireIds = new ArrayList<>();
    private Long clientId;
    private String responsableProjetId;
    private String responsableProjetUserLogin;
    private String responsableProjetMatricule;

    public Long getSocieteId() {
        return societeId;
    }

    public void setSocieteId(Long societeId) {
        this.societeId = societeId;
    }

    public List<Long> getSocieteIntermediaireIds() {
        return societeIntermediaireIds;
    }

    public void setSocieteIntermediaireIds(List<Long> societeIntermediaireIds) {
        this.societeIntermediaireIds = societeIntermediaireIds != null ? societeIntermediaireIds : new ArrayList<>();
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getResponsableProjetId() {
        return responsableProjetId;
    }

    public void setResponsableProjetId(String responsableProjetId) {
        this.responsableProjetId = responsableProjetId;
    }

    public String getResponsableProjetUserLogin() {
        return responsableProjetUserLogin;
    }

    public void setResponsableProjetUserLogin(String responsableProjetUserLogin) {
        this.responsableProjetUserLogin = responsableProjetUserLogin;
    }

    public String getResponsableProjetMatricule() {
        return responsableProjetMatricule;
    }

    public void setResponsableProjetMatricule(String responsableProjetMatricule) {
        this.responsableProjetMatricule = responsableProjetMatricule;
    }
}
