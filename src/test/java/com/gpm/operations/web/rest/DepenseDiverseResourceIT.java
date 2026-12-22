//package com.gpm.operations.web.rest;
//
//import static com.gpm.operations.web.rest.TestUtil.sameInstant;
//import static com.gpm.operations.web.rest.TestUtil.sameNumber;
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.hamcrest.Matchers.hasItem;
//import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//import com.gpm.operations.IntegrationTest;
//import com.gpm.operations.domain.DepenseDiverse;
//import com.gpm.operations.repository.DepenseDiverseRepository;
//import com.gpm.operations.service.dto.DepenseDiverseDTO;
//import com.gpm.operations.service.mapper.DepenseDiverseMapper;
//import java.math.BigDecimal;
//import java.time.Instant;
//import java.time.ZoneId;
//import java.time.ZoneOffset;
//import java.time.ZonedDateTime;
//import java.util.List;
//import java.util.Random;
//import java.util.concurrent.atomic.AtomicLong;
//import javax.persistence.EntityManager;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.http.MediaType;
//import org.springframework.security.test.context.support.WithMockUser;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.transaction.annotation.Transactional;
//
///**
// * Integration tests for the {@link DepenseDiverseResource} REST controller.
// */
//@IntegrationTest
//@AutoConfigureMockMvc
//@WithMockUser
//class DepenseDiverseResourceIT {
//
//    private static final BigDecimal DEFAULT_MONTANT = new BigDecimal(1);
//    private static final BigDecimal UPDATED_MONTANT = new BigDecimal(2);
//
//    private static final String DEFAULT_MOTIF = "AAAAAAAAAA";
//    private static final String UPDATED_MOTIF = "BBBBBBBBBB";
//
//    private static final Long DEFAULT_WORK_ORDER_ID = 1L;
//    private static final Long UPDATED_WORK_ORDER_ID = 2L;
//
//    private static final String DEFAULT_STATUT = "AAAAAAAAAA";
//    private static final String UPDATED_STATUT = "BBBBBBBBBB";
//
//    private static final ZonedDateTime DEFAULT_DATE = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
//    private static final ZonedDateTime UPDATED_DATE = ZonedDateTime.now(ZoneId.systemDefault()).withNano(0);
//
//    private static final String ENTITY_API_URL = "/api/depense-diverses";
//    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
//
//    private static Random random = new Random();
//    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
//
//    @Autowired
//    private DepenseDiverseRepository depenseDiverseRepository;
//
//    @Autowired
//    private DepenseDiverseMapper depenseDiverseMapper;
//
//    @Autowired
//    private EntityManager em;
//
//    @Autowired
//    private MockMvc restDepenseDiverseMockMvc;
//
//    private DepenseDiverse depenseDiverse;
//
//    /**
//     * Create an entity for this test.
//     *
//     * This is a static method, as tests for other entities might also need it,
//     * if they test an entity which requires the current entity.
//     */
//    public static DepenseDiverse createEntity(EntityManager em) {
//        DepenseDiverse depenseDiverse = new DepenseDiverse()
//            .montant(DEFAULT_MONTANT)
//            .motif(DEFAULT_MOTIF)
//            .workOrderId(DEFAULT_WORK_ORDER_ID)
//            .statut(DEFAULT_STATUT)
//            .date(DEFAULT_DATE);
//        return depenseDiverse;
//    }
//
//    /**
//     * Create an updated entity for this test.
//     *
//     * This is a static method, as tests for other entities might also need it,
//     * if they test an entity which requires the current entity.
//     */
//    public static DepenseDiverse createUpdatedEntity(EntityManager em) {
//        DepenseDiverse depenseDiverse = new DepenseDiverse()
//            .montant(UPDATED_MONTANT)
//            .motif(UPDATED_MOTIF)
//            .workOrderId(UPDATED_WORK_ORDER_ID)
//            .statut(UPDATED_STATUT)
//            .date(UPDATED_DATE);
//        return depenseDiverse;
//    }
//
//    @BeforeEach
//    public void initTest() {
//        depenseDiverse = createEntity(em);
//    }
//
//    @Test
//    @Transactional
//    void createDepenseDiverse() throws Exception {
//        int databaseSizeBeforeCreate = depenseDiverseRepository.findAll().size();
//        // Create the DepenseDiverse
//        DepenseDiverseDTO depenseDiverseDTO = depenseDiverseMapper.toDto(depenseDiverse);
//        restDepenseDiverseMockMvc
//            .perform(
//                post(ENTITY_API_URL)
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(depenseDiverseDTO))
//            )
//            .andExpect(status().isCreated());
//
//        // Validate the DepenseDiverse in the database
//        List<DepenseDiverse> depenseDiverseList = depenseDiverseRepository.findAll();
//        assertThat(depenseDiverseList).hasSize(databaseSizeBeforeCreate + 1);
//        DepenseDiverse testDepenseDiverse = depenseDiverseList.get(depenseDiverseList.size() - 1);
//        assertThat(testDepenseDiverse.getMontant()).isEqualByComparingTo(DEFAULT_MONTANT);
//        assertThat(testDepenseDiverse.getMotif()).isEqualTo(DEFAULT_MOTIF);
//        assertThat(testDepenseDiverse.getWorkOrderId()).isEqualTo(DEFAULT_WORK_ORDER_ID);
//        assertThat(testDepenseDiverse.getStatut()).isEqualTo(DEFAULT_STATUT);
//        assertThat(testDepenseDiverse.getDate()).isEqualTo(DEFAULT_DATE);
//    }
//
//    @Test
//    @Transactional
//    void createDepenseDiverseWithExistingId() throws Exception {
//        // Create the DepenseDiverse with an existing ID
//        depenseDiverse.setId(1L);
//        DepenseDiverseDTO depenseDiverseDTO = depenseDiverseMapper.toDto(depenseDiverse);
//
//        int databaseSizeBeforeCreate = depenseDiverseRepository.findAll().size();
//
//        // An entity with an existing ID cannot be created, so this API call must fail
//        restDepenseDiverseMockMvc
//            .perform(
//                post(ENTITY_API_URL)
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(depenseDiverseDTO))
//            )
//            .andExpect(status().isBadRequest());
//
//        // Validate the DepenseDiverse in the database
//        List<DepenseDiverse> depenseDiverseList = depenseDiverseRepository.findAll();
//        assertThat(depenseDiverseList).hasSize(databaseSizeBeforeCreate);
//    }
//
//    @Test
//    @Transactional
//    void checkMontantIsRequired() throws Exception {
//        int databaseSizeBeforeTest = depenseDiverseRepository.findAll().size();
//        // set the field null
//        depenseDiverse.setMontant(null);
//
//        // Create the DepenseDiverse, which fails.
//        DepenseDiverseDTO depenseDiverseDTO = depenseDiverseMapper.toDto(depenseDiverse);
//
//        restDepenseDiverseMockMvc
//            .perform(
//                post(ENTITY_API_URL)
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(depenseDiverseDTO))
//            )
//            .andExpect(status().isBadRequest());
//
//        List<DepenseDiverse> depenseDiverseList = depenseDiverseRepository.findAll();
//        assertThat(depenseDiverseList).hasSize(databaseSizeBeforeTest);
//    }
//
//    @Test
//    @Transactional
//    void getAllDepenseDiverses() throws Exception {
//        // Initialize the database
//        depenseDiverseRepository.saveAndFlush(depenseDiverse);
//
//        // Get all the depenseDiverseList
//        restDepenseDiverseMockMvc
//            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
//            .andExpect(status().isOk())
//            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
//            .andExpect(jsonPath("$.[*].id").value(hasItem(depenseDiverse.getId().intValue())))
//            .andExpect(jsonPath("$.[*].montant").value(hasItem(sameNumber(DEFAULT_MONTANT))))
//            .andExpect(jsonPath("$.[*].motif").value(hasItem(DEFAULT_MOTIF)))
//            .andExpect(jsonPath("$.[*].workOrderId").value(hasItem(DEFAULT_WORK_ORDER_ID.intValue())))
//            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT)))
//            .andExpect(jsonPath("$.[*].date").value(hasItem(sameInstant(DEFAULT_DATE))));
//    }
//
//    @Test
//    @Transactional
//    void getDepenseDiverse() throws Exception {
//        // Initialize the database
//        depenseDiverseRepository.saveAndFlush(depenseDiverse);
//
//        // Get the depenseDiverse
//        restDepenseDiverseMockMvc
//            .perform(get(ENTITY_API_URL_ID, depenseDiverse.getId()))
//            .andExpect(status().isOk())
//            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
//            .andExpect(jsonPath("$.id").value(depenseDiverse.getId().intValue()))
//            .andExpect(jsonPath("$.montant").value(sameNumber(DEFAULT_MONTANT)))
//            .andExpect(jsonPath("$.motif").value(DEFAULT_MOTIF))
//            .andExpect(jsonPath("$.workOrderId").value(DEFAULT_WORK_ORDER_ID.intValue()))
//            .andExpect(jsonPath("$.statut").value(DEFAULT_STATUT))
//            .andExpect(jsonPath("$.date").value(sameInstant(DEFAULT_DATE)));
//    }
//
//    @Test
//    @Transactional
//    void getNonExistingDepenseDiverse() throws Exception {
//        // Get the depenseDiverse
//        restDepenseDiverseMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
//    }
//
//    @Test
//    @Transactional
//    void putNewDepenseDiverse() throws Exception {
//        // Initialize the database
//        depenseDiverseRepository.saveAndFlush(depenseDiverse);
//
//        int databaseSizeBeforeUpdate = depenseDiverseRepository.findAll().size();
//
//        // Update the depenseDiverse
//        DepenseDiverse updatedDepenseDiverse = depenseDiverseRepository.findById(depenseDiverse.getId()).get();
//        // Disconnect from session so that the updates on updatedDepenseDiverse are not directly saved in db
//        em.detach(updatedDepenseDiverse);
//        updatedDepenseDiverse
//            .montant(UPDATED_MONTANT)
//            .motif(UPDATED_MOTIF)
//            .workOrderId(UPDATED_WORK_ORDER_ID)
//            .statut(UPDATED_STATUT)
//            .date(UPDATED_DATE);
//        DepenseDiverseDTO depenseDiverseDTO = depenseDiverseMapper.toDto(updatedDepenseDiverse);
//
//        restDepenseDiverseMockMvc
//            .perform(
//                put(ENTITY_API_URL_ID, depenseDiverseDTO.getId())
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(depenseDiverseDTO))
//            )
//            .andExpect(status().isOk());
//
//        // Validate the DepenseDiverse in the database
//        List<DepenseDiverse> depenseDiverseList = depenseDiverseRepository.findAll();
//        assertThat(depenseDiverseList).hasSize(databaseSizeBeforeUpdate);
//        DepenseDiverse testDepenseDiverse = depenseDiverseList.get(depenseDiverseList.size() - 1);
//        assertThat(testDepenseDiverse.getMontant()).isEqualTo(UPDATED_MONTANT);
//        assertThat(testDepenseDiverse.getMotif()).isEqualTo(UPDATED_MOTIF);
//        assertThat(testDepenseDiverse.getWorkOrderId()).isEqualTo(UPDATED_WORK_ORDER_ID);
//        assertThat(testDepenseDiverse.getStatut()).isEqualTo(UPDATED_STATUT);
//        assertThat(testDepenseDiverse.getDate()).isEqualTo(UPDATED_DATE);
//    }
//
//    @Test
//    @Transactional
//    void putNonExistingDepenseDiverse() throws Exception {
//        int databaseSizeBeforeUpdate = depenseDiverseRepository.findAll().size();
//        depenseDiverse.setId(count.incrementAndGet());
//
//        // Create the DepenseDiverse
//        DepenseDiverseDTO depenseDiverseDTO = depenseDiverseMapper.toDto(depenseDiverse);
//
//        // If the entity doesn't have an ID, it will throw BadRequestAlertException
//        restDepenseDiverseMockMvc
//            .perform(
//                put(ENTITY_API_URL_ID, depenseDiverseDTO.getId())
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(depenseDiverseDTO))
//            )
//            .andExpect(status().isBadRequest());
//
//        // Validate the DepenseDiverse in the database
//        List<DepenseDiverse> depenseDiverseList = depenseDiverseRepository.findAll();
//        assertThat(depenseDiverseList).hasSize(databaseSizeBeforeUpdate);
//    }
//
//    @Test
//    @Transactional
//    void putWithIdMismatchDepenseDiverse() throws Exception {
//        int databaseSizeBeforeUpdate = depenseDiverseRepository.findAll().size();
//        depenseDiverse.setId(count.incrementAndGet());
//
//        // Create the DepenseDiverse
//        DepenseDiverseDTO depenseDiverseDTO = depenseDiverseMapper.toDto(depenseDiverse);
//
//        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
//        restDepenseDiverseMockMvc
//            .perform(
//                put(ENTITY_API_URL_ID, count.incrementAndGet())
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(depenseDiverseDTO))
//            )
//            .andExpect(status().isBadRequest());
//
//        // Validate the DepenseDiverse in the database
//        List<DepenseDiverse> depenseDiverseList = depenseDiverseRepository.findAll();
//        assertThat(depenseDiverseList).hasSize(databaseSizeBeforeUpdate);
//    }
//
//    @Test
//    @Transactional
//    void putWithMissingIdPathParamDepenseDiverse() throws Exception {
//        int databaseSizeBeforeUpdate = depenseDiverseRepository.findAll().size();
//        depenseDiverse.setId(count.incrementAndGet());
//
//        // Create the DepenseDiverse
//        DepenseDiverseDTO depenseDiverseDTO = depenseDiverseMapper.toDto(depenseDiverse);
//
//        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
//        restDepenseDiverseMockMvc
//            .perform(
//                put(ENTITY_API_URL)
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(depenseDiverseDTO))
//            )
//            .andExpect(status().isMethodNotAllowed());
//
//        // Validate the DepenseDiverse in the database
//        List<DepenseDiverse> depenseDiverseList = depenseDiverseRepository.findAll();
//        assertThat(depenseDiverseList).hasSize(databaseSizeBeforeUpdate);
//    }
//
//    @Test
//    @Transactional
//    void partialUpdateDepenseDiverseWithPatch() throws Exception {
//        // Initialize the database
//        depenseDiverseRepository.saveAndFlush(depenseDiverse);
//
//        int databaseSizeBeforeUpdate = depenseDiverseRepository.findAll().size();
//
//        // Update the depenseDiverse using partial update
//        DepenseDiverse partialUpdatedDepenseDiverse = new DepenseDiverse();
//        partialUpdatedDepenseDiverse.setId(depenseDiverse.getId());
//
//        partialUpdatedDepenseDiverse.montant(UPDATED_MONTANT).statut(UPDATED_STATUT);
//
//        restDepenseDiverseMockMvc
//            .perform(
//                patch(ENTITY_API_URL_ID, partialUpdatedDepenseDiverse.getId())
//                    .with(csrf())
//                    .contentType("application/merge-patch+json")
//                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedDepenseDiverse))
//            )
//            .andExpect(status().isOk());
//
//        // Validate the DepenseDiverse in the database
//        List<DepenseDiverse> depenseDiverseList = depenseDiverseRepository.findAll();
//        assertThat(depenseDiverseList).hasSize(databaseSizeBeforeUpdate);
//        DepenseDiverse testDepenseDiverse = depenseDiverseList.get(depenseDiverseList.size() - 1);
//        assertThat(testDepenseDiverse.getMontant()).isEqualByComparingTo(UPDATED_MONTANT);
//        assertThat(testDepenseDiverse.getMotif()).isEqualTo(DEFAULT_MOTIF);
//        assertThat(testDepenseDiverse.getWorkOrderId()).isEqualTo(DEFAULT_WORK_ORDER_ID);
//        assertThat(testDepenseDiverse.getStatut()).isEqualTo(UPDATED_STATUT);
//        assertThat(testDepenseDiverse.getDate()).isEqualTo(DEFAULT_DATE);
//    }
//
//    @Test
//    @Transactional
//    void fullUpdateDepenseDiverseWithPatch() throws Exception {
//        // Initialize the database
//        depenseDiverseRepository.saveAndFlush(depenseDiverse);
//
//        int databaseSizeBeforeUpdate = depenseDiverseRepository.findAll().size();
//
//        // Update the depenseDiverse using partial update
//        DepenseDiverse partialUpdatedDepenseDiverse = new DepenseDiverse();
//        partialUpdatedDepenseDiverse.setId(depenseDiverse.getId());
//
//        partialUpdatedDepenseDiverse
//            .montant(UPDATED_MONTANT)
//            .motif(UPDATED_MOTIF)
//            .workOrderId(UPDATED_WORK_ORDER_ID)
//            .statut(UPDATED_STATUT)
//            .date(UPDATED_DATE);
//
//        restDepenseDiverseMockMvc
//            .perform(
//                patch(ENTITY_API_URL_ID, partialUpdatedDepenseDiverse.getId())
//                    .with(csrf())
//                    .contentType("application/merge-patch+json")
//                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedDepenseDiverse))
//            )
//            .andExpect(status().isOk());
//
//        // Validate the DepenseDiverse in the database
//        List<DepenseDiverse> depenseDiverseList = depenseDiverseRepository.findAll();
//        assertThat(depenseDiverseList).hasSize(databaseSizeBeforeUpdate);
//        DepenseDiverse testDepenseDiverse = depenseDiverseList.get(depenseDiverseList.size() - 1);
//        assertThat(testDepenseDiverse.getMontant()).isEqualByComparingTo(UPDATED_MONTANT);
//        assertThat(testDepenseDiverse.getMotif()).isEqualTo(UPDATED_MOTIF);
//        assertThat(testDepenseDiverse.getWorkOrderId()).isEqualTo(UPDATED_WORK_ORDER_ID);
//        assertThat(testDepenseDiverse.getStatut()).isEqualTo(UPDATED_STATUT);
//        assertThat(testDepenseDiverse.getDate()).isEqualTo(UPDATED_DATE);
//    }
//
//    @Test
//    @Transactional
//    void patchNonExistingDepenseDiverse() throws Exception {
//        int databaseSizeBeforeUpdate = depenseDiverseRepository.findAll().size();
//        depenseDiverse.setId(count.incrementAndGet());
//
//        // Create the DepenseDiverse
//        DepenseDiverseDTO depenseDiverseDTO = depenseDiverseMapper.toDto(depenseDiverse);
//
//        // If the entity doesn't have an ID, it will throw BadRequestAlertException
//        restDepenseDiverseMockMvc
//            .perform(
//                patch(ENTITY_API_URL_ID, depenseDiverseDTO.getId())
//                    .with(csrf())
//                    .contentType("application/merge-patch+json")
//                    .content(TestUtil.convertObjectToJsonBytes(depenseDiverseDTO))
//            )
//            .andExpect(status().isBadRequest());
//
//        // Validate the DepenseDiverse in the database
//        List<DepenseDiverse> depenseDiverseList = depenseDiverseRepository.findAll();
//        assertThat(depenseDiverseList).hasSize(databaseSizeBeforeUpdate);
//    }
//
//    @Test
//    @Transactional
//    void patchWithIdMismatchDepenseDiverse() throws Exception {
//        int databaseSizeBeforeUpdate = depenseDiverseRepository.findAll().size();
//        depenseDiverse.setId(count.incrementAndGet());
//
//        // Create the DepenseDiverse
//        DepenseDiverseDTO depenseDiverseDTO = depenseDiverseMapper.toDto(depenseDiverse);
//
//        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
//        restDepenseDiverseMockMvc
//            .perform(
//                patch(ENTITY_API_URL_ID, count.incrementAndGet())
//                    .with(csrf())
//                    .contentType("application/merge-patch+json")
//                    .content(TestUtil.convertObjectToJsonBytes(depenseDiverseDTO))
//            )
//            .andExpect(status().isBadRequest());
//
//        // Validate the DepenseDiverse in the database
//        List<DepenseDiverse> depenseDiverseList = depenseDiverseRepository.findAll();
//        assertThat(depenseDiverseList).hasSize(databaseSizeBeforeUpdate);
//    }
//
//    @Test
//    @Transactional
//    void patchWithMissingIdPathParamDepenseDiverse() throws Exception {
//        int databaseSizeBeforeUpdate = depenseDiverseRepository.findAll().size();
//        depenseDiverse.setId(count.incrementAndGet());
//
//        // Create the DepenseDiverse
//        DepenseDiverseDTO depenseDiverseDTO = depenseDiverseMapper.toDto(depenseDiverse);
//
//        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
//        restDepenseDiverseMockMvc
//            .perform(
//                patch(ENTITY_API_URL)
//                    .with(csrf())
//                    .contentType("application/merge-patch+json")
//                    .content(TestUtil.convertObjectToJsonBytes(depenseDiverseDTO))
//            )
//            .andExpect(status().isMethodNotAllowed());
//
//        // Validate the DepenseDiverse in the database
//        List<DepenseDiverse> depenseDiverseList = depenseDiverseRepository.findAll();
//        assertThat(depenseDiverseList).hasSize(databaseSizeBeforeUpdate);
//    }
//
//    @Test
//    @Transactional
//    void deleteDepenseDiverse() throws Exception {
//        // Initialize the database
//        depenseDiverseRepository.saveAndFlush(depenseDiverse);
//
//        int databaseSizeBeforeDelete = depenseDiverseRepository.findAll().size();
//
//        // Delete the depenseDiverse
//        restDepenseDiverseMockMvc
//            .perform(delete(ENTITY_API_URL_ID, depenseDiverse.getId()).with(csrf()).accept(MediaType.APPLICATION_JSON))
//            .andExpect(status().isNoContent());
//
//        // Validate the database contains one less item
//        List<DepenseDiverse> depenseDiverseList = depenseDiverseRepository.findAll();
//        assertThat(depenseDiverseList).hasSize(databaseSizeBeforeDelete - 1);
//    }
//}
