package com.gpm.operations.web.rest;

import com.gpm.operations.repository.MotifDemandeEspeceRepository;
import com.gpm.operations.service.MotifDemandeEspeceService;
import com.gpm.operations.service.dto.MotifDemandeEspeceDTO;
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
 * REST controller for managing {@link com.gpm.operations.domain.MotifDemandeEspece}.
 */
@RestController
@RequestMapping("/api")
public class MotifDemandeEspeceResource {

    private final Logger log = LoggerFactory.getLogger(MotifDemandeEspeceResource.class);

    private static final String ENTITY_NAME = "operationsServiceMotifDemandeEspece";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final MotifDemandeEspeceService motifDemandeEspeceService;

    private final MotifDemandeEspeceRepository motifDemandeEspeceRepository;

    public MotifDemandeEspeceResource(
        MotifDemandeEspeceService motifDemandeEspeceService,
        MotifDemandeEspeceRepository motifDemandeEspeceRepository
    ) {
        this.motifDemandeEspeceService = motifDemandeEspeceService;
        this.motifDemandeEspeceRepository = motifDemandeEspeceRepository;
    }

    /**
     * {@code POST  /motif-demande-especes} : Create a new motifDemandeEspece.
     *
     * @param motifDemandeEspeceDTO the motifDemandeEspeceDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new motifDemandeEspeceDTO, or with status {@code 400 (Bad Request)} if the motifDemandeEspece has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/motif-demande-especes")
    public ResponseEntity<MotifDemandeEspeceDTO> createMotifDemandeEspece(@Valid @RequestBody MotifDemandeEspeceDTO motifDemandeEspeceDTO)
        throws URISyntaxException {
        log.debug("REST request to save MotifDemandeEspece : {}", motifDemandeEspeceDTO);
        if (motifDemandeEspeceDTO.getId() != null) {
            throw new BadRequestAlertException("A new motifDemandeEspece cannot already have an ID", ENTITY_NAME, "idexists");
        }
        MotifDemandeEspeceDTO result = motifDemandeEspeceService.save(motifDemandeEspeceDTO);
        return ResponseEntity
            .created(new URI("/api/motif-demande-especes/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /motif-demande-especes/:id} : Updates an existing motifDemandeEspece.
     *
     * @param id the id of the motifDemandeEspeceDTO to save.
     * @param motifDemandeEspeceDTO the motifDemandeEspeceDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated motifDemandeEspeceDTO,
     * or with status {@code 400 (Bad Request)} if the motifDemandeEspeceDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the motifDemandeEspeceDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/motif-demande-especes/{id}")
    public ResponseEntity<MotifDemandeEspeceDTO> updateMotifDemandeEspece(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody MotifDemandeEspeceDTO motifDemandeEspeceDTO
    ) throws URISyntaxException {
        log.debug("REST request to update MotifDemandeEspece : {}, {}", id, motifDemandeEspeceDTO);
        if (motifDemandeEspeceDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, motifDemandeEspeceDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!motifDemandeEspeceRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        MotifDemandeEspeceDTO result = motifDemandeEspeceService.save(motifDemandeEspeceDTO);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, motifDemandeEspeceDTO.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /motif-demande-especes/:id} : Partial updates given fields of an existing motifDemandeEspece, field will ignore if it is null
     *
     * @param id the id of the motifDemandeEspeceDTO to save.
     * @param motifDemandeEspeceDTO the motifDemandeEspeceDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated motifDemandeEspeceDTO,
     * or with status {@code 400 (Bad Request)} if the motifDemandeEspeceDTO is not valid,
     * or with status {@code 404 (Not Found)} if the motifDemandeEspeceDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the motifDemandeEspeceDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/motif-demande-especes/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<MotifDemandeEspeceDTO> partialUpdateMotifDemandeEspece(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody MotifDemandeEspeceDTO motifDemandeEspeceDTO
    ) throws URISyntaxException {
        log.debug("REST request to partial update MotifDemandeEspece partially : {}, {}", id, motifDemandeEspeceDTO);
        if (motifDemandeEspeceDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, motifDemandeEspeceDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!motifDemandeEspeceRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<MotifDemandeEspeceDTO> result = motifDemandeEspeceService.partialUpdate(motifDemandeEspeceDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, motifDemandeEspeceDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /motif-demande-especes} : get all the motifDemandeEspeces.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of motifDemandeEspeces in body.
     */
    @GetMapping("/motif-demande-especes")
    public List<MotifDemandeEspeceDTO> getAllMotifDemandeEspeces() {
        log.debug("REST request to get all MotifDemandeEspeces");
        return motifDemandeEspeceService.findAll();
    }

    /**
     * {@code GET  /motif-demande-especes/:id} : get the "id" motifDemandeEspece.
     *
     * @param id the id of the motifDemandeEspeceDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the motifDemandeEspeceDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/motif-demande-especes/{id}")
    public ResponseEntity<MotifDemandeEspeceDTO> getMotifDemandeEspece(@PathVariable Long id) {
        log.debug("REST request to get MotifDemandeEspece : {}", id);
        Optional<MotifDemandeEspeceDTO> motifDemandeEspeceDTO = motifDemandeEspeceService.findOne(id);
        return ResponseUtil.wrapOrNotFound(motifDemandeEspeceDTO);
    }

    /**
     * {@code DELETE  /motif-demande-especes/:id} : delete the "id" motifDemandeEspece.
     *
     * @param id the id of the motifDemandeEspeceDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/motif-demande-especes/{id}")
    public ResponseEntity<Void> deleteMotifDemandeEspece(@PathVariable Long id) {
        log.debug("REST request to delete MotifDemandeEspece : {}", id);
        motifDemandeEspeceService.delete(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
