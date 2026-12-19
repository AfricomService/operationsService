package com.gpm.operations.web.rest;

import com.gpm.operations.repository.DemandeEspeceRepository;
import com.gpm.operations.service.DemandeEspeceService;
import com.gpm.operations.service.dto.DemandeEspeceDTO;
import com.gpm.operations.web.rest.errors.BadRequestAlertException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.gpm.operations.domain.DemandeEspece}.
 */
@RestController
@RequestMapping("/api")
public class DemandeEspeceResource {

    private final Logger log = LoggerFactory.getLogger(DemandeEspeceResource.class);

    private static final String ENTITY_NAME = "operationsServiceDemandeEspece";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final DemandeEspeceService demandeEspeceService;

    private final DemandeEspeceRepository demandeEspeceRepository;

    public DemandeEspeceResource(DemandeEspeceService demandeEspeceService, DemandeEspeceRepository demandeEspeceRepository) {
        this.demandeEspeceService = demandeEspeceService;
        this.demandeEspeceRepository = demandeEspeceRepository;
    }

    /**
     * {@code POST  /demande-especes} : Create a new demandeEspece.
     *
     * @param demandeEspeceDTO the demandeEspeceDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new demandeEspeceDTO, or with status {@code 400 (Bad Request)} if the demandeEspece has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/demande-especes")
    public ResponseEntity<DemandeEspeceDTO> createDemandeEspece(@Valid @RequestBody DemandeEspeceDTO demandeEspeceDTO)
        throws URISyntaxException {
        log.debug("REST request to save DemandeEspece : {}", demandeEspeceDTO);
        if (demandeEspeceDTO.getId() != null) {
            throw new BadRequestAlertException("A new demandeEspece cannot already have an ID", ENTITY_NAME, "idexists");
        }
        DemandeEspeceDTO result = demandeEspeceService.create(demandeEspeceDTO);
        return ResponseEntity
            .created(new URI("/api/demande-especes/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /demande-especes/:id} : Updates an existing demandeEspece.
     *
     * @param id the id of the demandeEspeceDTO to save.
     * @param demandeEspeceDTO the demandeEspeceDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated demandeEspeceDTO,
     * or with status {@code 400 (Bad Request)} if the demandeEspeceDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the demandeEspeceDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/demande-especes/{id}")
    public ResponseEntity<DemandeEspeceDTO> updateDemandeEspece(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DemandeEspeceDTO demandeEspeceDTO
    ) throws URISyntaxException {
        log.debug("REST request to update DemandeEspece : {}, {}", id, demandeEspeceDTO);
        if (demandeEspeceDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, demandeEspeceDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!demandeEspeceRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        DemandeEspeceDTO result = demandeEspeceService.update(demandeEspeceDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, demandeEspeceDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /demande-especes/:id} : Partial updates given fields of an existing demandeEspece, field will ignore if it is null
     *
     * @param id the id of the demandeEspeceDTO to save.
     * @param demandeEspeceDTO the demandeEspeceDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated demandeEspeceDTO,
     * or with status {@code 400 (Bad Request)} if the demandeEspeceDTO is not valid,
     * or with status {@code 404 (Not Found)} if the demandeEspeceDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the demandeEspeceDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/demande-especes/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<DemandeEspeceDTO> partialUpdateDemandeEspece(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DemandeEspeceDTO demandeEspeceDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update DemandeEspece partially : {}, {}", id, demandeEspeceDTO);
        if (demandeEspeceDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, demandeEspeceDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!demandeEspeceRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DemandeEspeceDTO> result = demandeEspeceService.partialUpdate(demandeEspeceDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, demandeEspeceDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /demande-especes} : get all the demandeEspeces.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of demandeEspeces in body.
     */
    @GetMapping("/demande-especes")
    public List<DemandeEspeceDTO> getAllDemandeEspeces() {
        log.debug("REST request to get all DemandeEspeces");
        return demandeEspeceService.findAll();
    }

    /**
     * {@code GET  /demande-especes/work-order/:workOrderId} : demandes espèce d'un work order (ACL appliquées).
     */
    @GetMapping("/demande-especes/work-order/{workOrderId}")
    public List<DemandeEspeceDTO> getDemandeEspecesByWorkOrder(@PathVariable Long workOrderId) {
        log.debug("REST request to get DemandeEspeces of WorkOrder : {}", workOrderId);
        return demandeEspeceService.findByWorkOrder(workOrderId);
    }

    /**
     * {@code GET  /demande-especes/:id} : get the "id" demandeEspece.
     *
     * @param id the id of the demandeEspeceDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the demandeEspeceDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/demande-especes/{id}")
    public ResponseEntity<DemandeEspeceDTO> getDemandeEspece(@PathVariable Long id) {
        log.debug("REST request to get DemandeEspece : {}", id);
        Optional<DemandeEspeceDTO> demandeEspeceDTO = demandeEspeceService.findOne(id);
        return ResponseUtil.wrapOrNotFound(demandeEspeceDTO);
    }

    /**
     * {@code PUT  /demande-especes/:id/valider} : passe la demande au statut VALIDER.
     */
    @PutMapping("/demande-especes/{id}/valider")
    public ResponseEntity<DemandeEspeceDTO> validerDemandeEspece(@PathVariable Long id) {
        log.debug("REST request to validate DemandeEspece : {}", id);
        DemandeEspeceDTO result = demandeEspeceService.valider(id);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .body(result);
    }

    /**
     * {@code DELETE  /demande-especes/:id} : delete the "id" demandeEspece.
     *
     * @param id the id of the demandeEspeceDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/demande-especes/{id}")
    public ResponseEntity<Void> deleteDemandeEspece(@PathVariable Long id) {
        log.debug("REST request to delete DemandeEspece : {}", id);
        demandeEspeceService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
