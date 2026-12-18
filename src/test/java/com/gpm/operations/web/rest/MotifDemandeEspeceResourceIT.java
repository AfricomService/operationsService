package com.gpm.operations.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.gpm.operations.IntegrationTest;
import com.gpm.operations.domain.MotifDemandeEspece;
import com.gpm.operations.repository.MotifDemandeEspeceRepository;
import com.gpm.operations.service.dto.MotifDemandeEspeceDTO;
import com.gpm.operations.service.mapper.MotifDemandeEspeceMapper;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import javax.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link MotifDemandeEspeceResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class MotifDemandeEspeceResourceIT {

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/motif-demande-especes";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private MotifDemandeEspeceRepository motifDemandeEspeceRepository;

    @Autowired
    private MotifDemandeEspeceMapper motifDemandeEspeceMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restMotifDemandeEspeceMockMvc;

    private MotifDemandeEspece motifDemandeEspece;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static MotifDemandeEspece createEntity(EntityManager em) {
        MotifDemandeEspece motifDemandeEspece = new MotifDemandeEspece().nom(DEFAULT_NOM).description(DEFAULT_DESCRIPTION);
        return motifDemandeEspece;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static MotifDemandeEspece createUpdatedEntity(EntityManager em) {
        MotifDemandeEspece motifDemandeEspece = new MotifDemandeEspece().nom(UPDATED_NOM).description(UPDATED_DESCRIPTION);
        return motifDemandeEspece;
    }

    @BeforeEach
    public void initTest() {
        motifDemandeEspece = createEntity(em);
    }

    @Test
    @Transactional
    void createMotifDemandeEspece() throws Exception {
        int databaseSizeBeforeCreate = motifDemandeEspeceRepository.findAll().size();
        // Create the MotifDemandeEspece
        MotifDemandeEspeceDTO motifDemandeEspeceDTO = motifDemandeEspeceMapper.toDto(motifDemandeEspece);
        restMotifDemandeEspeceMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(motifDemandeEspeceDTO))
            )
            .andExpect(status().isCreated());

        // Validate the MotifDemandeEspece in the database
        List<MotifDemandeEspece> motifDemandeEspeceList = motifDemandeEspeceRepository.findAll();
        assertThat(motifDemandeEspeceList).hasSize(databaseSizeBeforeCreate + 1);
        MotifDemandeEspece testMotifDemandeEspece = motifDemandeEspeceList.get(motifDemandeEspeceList.size() - 1);
        assertThat(testMotifDemandeEspece.getNom()).isEqualTo(DEFAULT_NOM);
        assertThat(testMotifDemandeEspece.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
    }

    @Test
    @Transactional
    void createMotifDemandeEspeceWithExistingId() throws Exception {
        // Create the MotifDemandeEspece with an existing ID
        motifDemandeEspece.setId(1L);
        MotifDemandeEspeceDTO motifDemandeEspeceDTO = motifDemandeEspeceMapper.toDto(motifDemandeEspece);

        int databaseSizeBeforeCreate = motifDemandeEspeceRepository.findAll().size();

        // An entity with an existing ID cannot be created, so this API call must fail
        restMotifDemandeEspeceMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(motifDemandeEspeceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MotifDemandeEspece in the database
        List<MotifDemandeEspece> motifDemandeEspeceList = motifDemandeEspeceRepository.findAll();
        assertThat(motifDemandeEspeceList).hasSize(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        int databaseSizeBeforeTest = motifDemandeEspeceRepository.findAll().size();
        // set the field null
        motifDemandeEspece.setNom(null);

        // Create the MotifDemandeEspece, which fails.
        MotifDemandeEspeceDTO motifDemandeEspeceDTO = motifDemandeEspeceMapper.toDto(motifDemandeEspece);

        restMotifDemandeEspeceMockMvc
            .perform(
                post(ENTITY_API_URL)
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(motifDemandeEspeceDTO))
            )
            .andExpect(status().isBadRequest());

        List<MotifDemandeEspece> motifDemandeEspeceList = motifDemandeEspeceRepository.findAll();
        assertThat(motifDemandeEspeceList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllMotifDemandeEspeces() throws Exception {
        // Initialize the database
        motifDemandeEspeceRepository.saveAndFlush(motifDemandeEspece);

        // Get all the motifDemandeEspeceList
        restMotifDemandeEspeceMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(motifDemandeEspece.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)));
    }

    @Test
    @Transactional
    void getMotifDemandeEspece() throws Exception {
        // Initialize the database
        motifDemandeEspeceRepository.saveAndFlush(motifDemandeEspece);

        // Get the motifDemandeEspece
        restMotifDemandeEspeceMockMvc
            .perform(get(ENTITY_API_URL_ID, motifDemandeEspece.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(motifDemandeEspece.getId().intValue()))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION));
    }

    @Test
    @Transactional
    void getNonExistingMotifDemandeEspece() throws Exception {
        // Get the motifDemandeEspece
        restMotifDemandeEspeceMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putNewMotifDemandeEspece() throws Exception {
        // Initialize the database
        motifDemandeEspeceRepository.saveAndFlush(motifDemandeEspece);

        int databaseSizeBeforeUpdate = motifDemandeEspeceRepository.findAll().size();

        // Update the motifDemandeEspece
        MotifDemandeEspece updatedMotifDemandeEspece = motifDemandeEspeceRepository.findById(motifDemandeEspece.getId()).get();
        // Disconnect from session so that the updates on updatedMotifDemandeEspece are not directly saved in db
        em.detach(updatedMotifDemandeEspece);
        updatedMotifDemandeEspece.nom(UPDATED_NOM).description(UPDATED_DESCRIPTION);
        MotifDemandeEspeceDTO motifDemandeEspeceDTO = motifDemandeEspeceMapper.toDto(updatedMotifDemandeEspece);

        restMotifDemandeEspeceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, motifDemandeEspeceDTO.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(motifDemandeEspeceDTO))
            )
            .andExpect(status().isOk());

        // Validate the MotifDemandeEspece in the database
        List<MotifDemandeEspece> motifDemandeEspeceList = motifDemandeEspeceRepository.findAll();
        assertThat(motifDemandeEspeceList).hasSize(databaseSizeBeforeUpdate);
        MotifDemandeEspece testMotifDemandeEspece = motifDemandeEspeceList.get(motifDemandeEspeceList.size() - 1);
        assertThat(testMotifDemandeEspece.getNom()).isEqualTo(UPDATED_NOM);
        assertThat(testMotifDemandeEspece.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void putNonExistingMotifDemandeEspece() throws Exception {
        int databaseSizeBeforeUpdate = motifDemandeEspeceRepository.findAll().size();
        motifDemandeEspece.setId(count.incrementAndGet());

        // Create the MotifDemandeEspece
        MotifDemandeEspeceDTO motifDemandeEspeceDTO = motifDemandeEspeceMapper.toDto(motifDemandeEspece);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMotifDemandeEspeceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, motifDemandeEspeceDTO.getId())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(motifDemandeEspeceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MotifDemandeEspece in the database
        List<MotifDemandeEspece> motifDemandeEspeceList = motifDemandeEspeceRepository.findAll();
        assertThat(motifDemandeEspeceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchMotifDemandeEspece() throws Exception {
        int databaseSizeBeforeUpdate = motifDemandeEspeceRepository.findAll().size();
        motifDemandeEspece.setId(count.incrementAndGet());

        // Create the MotifDemandeEspece
        MotifDemandeEspeceDTO motifDemandeEspeceDTO = motifDemandeEspeceMapper.toDto(motifDemandeEspece);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMotifDemandeEspeceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, count.incrementAndGet())
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(motifDemandeEspeceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MotifDemandeEspece in the database
        List<MotifDemandeEspece> motifDemandeEspeceList = motifDemandeEspeceRepository.findAll();
        assertThat(motifDemandeEspeceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamMotifDemandeEspece() throws Exception {
        int databaseSizeBeforeUpdate = motifDemandeEspeceRepository.findAll().size();
        motifDemandeEspece.setId(count.incrementAndGet());

        // Create the MotifDemandeEspece
        MotifDemandeEspeceDTO motifDemandeEspeceDTO = motifDemandeEspeceMapper.toDto(motifDemandeEspece);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMotifDemandeEspeceMockMvc
            .perform(
                put(ENTITY_API_URL)
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(motifDemandeEspeceDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the MotifDemandeEspece in the database
        List<MotifDemandeEspece> motifDemandeEspeceList = motifDemandeEspeceRepository.findAll();
        assertThat(motifDemandeEspeceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateMotifDemandeEspeceWithPatch() throws Exception {
        // Initialize the database
        motifDemandeEspeceRepository.saveAndFlush(motifDemandeEspece);

        int databaseSizeBeforeUpdate = motifDemandeEspeceRepository.findAll().size();

        // Update the motifDemandeEspece using partial update
        MotifDemandeEspece partialUpdatedMotifDemandeEspece = new MotifDemandeEspece();
        partialUpdatedMotifDemandeEspece.setId(motifDemandeEspece.getId());

        partialUpdatedMotifDemandeEspece.nom(UPDATED_NOM).description(UPDATED_DESCRIPTION);

        restMotifDemandeEspeceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMotifDemandeEspece.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedMotifDemandeEspece))
            )
            .andExpect(status().isOk());

        // Validate the MotifDemandeEspece in the database
        List<MotifDemandeEspece> motifDemandeEspeceList = motifDemandeEspeceRepository.findAll();
        assertThat(motifDemandeEspeceList).hasSize(databaseSizeBeforeUpdate);
        MotifDemandeEspece testMotifDemandeEspece = motifDemandeEspeceList.get(motifDemandeEspeceList.size() - 1);
        assertThat(testMotifDemandeEspece.getNom()).isEqualTo(UPDATED_NOM);
        assertThat(testMotifDemandeEspece.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void fullUpdateMotifDemandeEspeceWithPatch() throws Exception {
        // Initialize the database
        motifDemandeEspeceRepository.saveAndFlush(motifDemandeEspece);

        int databaseSizeBeforeUpdate = motifDemandeEspeceRepository.findAll().size();

        // Update the motifDemandeEspece using partial update
        MotifDemandeEspece partialUpdatedMotifDemandeEspece = new MotifDemandeEspece();
        partialUpdatedMotifDemandeEspece.setId(motifDemandeEspece.getId());

        partialUpdatedMotifDemandeEspece.nom(UPDATED_NOM).description(UPDATED_DESCRIPTION);

        restMotifDemandeEspeceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMotifDemandeEspece.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedMotifDemandeEspece))
            )
            .andExpect(status().isOk());

        // Validate the MotifDemandeEspece in the database
        List<MotifDemandeEspece> motifDemandeEspeceList = motifDemandeEspeceRepository.findAll();
        assertThat(motifDemandeEspeceList).hasSize(databaseSizeBeforeUpdate);
        MotifDemandeEspece testMotifDemandeEspece = motifDemandeEspeceList.get(motifDemandeEspeceList.size() - 1);
        assertThat(testMotifDemandeEspece.getNom()).isEqualTo(UPDATED_NOM);
        assertThat(testMotifDemandeEspece.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void patchNonExistingMotifDemandeEspece() throws Exception {
        int databaseSizeBeforeUpdate = motifDemandeEspeceRepository.findAll().size();
        motifDemandeEspece.setId(count.incrementAndGet());

        // Create the MotifDemandeEspece
        MotifDemandeEspeceDTO motifDemandeEspeceDTO = motifDemandeEspeceMapper.toDto(motifDemandeEspece);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMotifDemandeEspeceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, motifDemandeEspeceDTO.getId())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(motifDemandeEspeceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MotifDemandeEspece in the database
        List<MotifDemandeEspece> motifDemandeEspeceList = motifDemandeEspeceRepository.findAll();
        assertThat(motifDemandeEspeceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchMotifDemandeEspece() throws Exception {
        int databaseSizeBeforeUpdate = motifDemandeEspeceRepository.findAll().size();
        motifDemandeEspece.setId(count.incrementAndGet());

        // Create the MotifDemandeEspece
        MotifDemandeEspeceDTO motifDemandeEspeceDTO = motifDemandeEspeceMapper.toDto(motifDemandeEspece);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMotifDemandeEspeceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, count.incrementAndGet())
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(motifDemandeEspeceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MotifDemandeEspece in the database
        List<MotifDemandeEspece> motifDemandeEspeceList = motifDemandeEspeceRepository.findAll();
        assertThat(motifDemandeEspeceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamMotifDemandeEspece() throws Exception {
        int databaseSizeBeforeUpdate = motifDemandeEspeceRepository.findAll().size();
        motifDemandeEspece.setId(count.incrementAndGet());

        // Create the MotifDemandeEspece
        MotifDemandeEspeceDTO motifDemandeEspeceDTO = motifDemandeEspeceMapper.toDto(motifDemandeEspece);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMotifDemandeEspeceMockMvc
            .perform(
                patch(ENTITY_API_URL)
                    .with(csrf())
                    .contentType("application/merge-patch+json")
                    .content(TestUtil.convertObjectToJsonBytes(motifDemandeEspeceDTO))
            )
            .andExpect(status().isMethodNotAllowed());

        // Validate the MotifDemandeEspece in the database
        List<MotifDemandeEspece> motifDemandeEspeceList = motifDemandeEspeceRepository.findAll();
        assertThat(motifDemandeEspeceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteMotifDemandeEspece() throws Exception {
        // Initialize the database
        motifDemandeEspeceRepository.saveAndFlush(motifDemandeEspece);

        int databaseSizeBeforeDelete = motifDemandeEspeceRepository.findAll().size();

        // Delete the motifDemandeEspece
        restMotifDemandeEspeceMockMvc
            .perform(delete(ENTITY_API_URL_ID, motifDemandeEspece.getId()).with(csrf()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<MotifDemandeEspece> motifDemandeEspeceList = motifDemandeEspeceRepository.findAll();
        assertThat(motifDemandeEspeceList).hasSize(databaseSizeBeforeDelete - 1);
    }
}
