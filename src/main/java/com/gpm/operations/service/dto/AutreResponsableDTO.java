package com.gpm.operations.service.dto;

import java.io.Serializable;

/**
 * Minimal DTO representing OtExterneAutreResponsableDTO / BonCommandeAutreResponsableDTO from financeService.
 */
public class AutreResponsableDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long contactSocieteId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getContactSocieteId() {
        return contactSocieteId;
    }

    public void setContactSocieteId(Long contactSocieteId) {
        this.contactSocieteId = contactSocieteId;
    }
}
