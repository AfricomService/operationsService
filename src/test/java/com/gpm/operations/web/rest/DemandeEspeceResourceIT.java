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
//import com.gpm.operations.domain.DemandeEspece;
//import com.gpm.operations.repository.DemandeEspeceRepository;
//import com.gpm.operations.service.dto.DemandeEspeceDTO;
//import com.gpm.operations.service.mapper.DemandeEspeceMapper;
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
// * Integration tests for the {@link DemandeEspeceResource} REST controller.
// */
//@IntegrationTest
//@AutoConfigureMockMvc
//@WithMockUser
//class DemandeEspeceResourceIT {
//
//    private static final BigDecimal DEFAULT_MONTANT = new BigDecimal(1);
//    private static final BigDecimal UPDATED_MONTANT = new BigDecimal(2);
//
//    private static final String DEFAULT_MOTIF = "AAAAAAAAAA";
//    private static final String UPDATED_MOTIF = "BBBBBBBBBB";
//
//    private static final Long DEFAULT_BENEFICIAIRE_ID = 1L;
//    private static final Long UPDATED_BENEFICIAIRE_ID = 2L;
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
//    private static final String ENTITY_API_URL = "/api/demande-especes";
//    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
//
//    private static Random random = new Random();
//    private static AtomicLong count = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
//
//    @Autowired
//    private DemandeEspeceRepository demandeEspeceRepository;
//
//    @Autowired
//    private DemandeEspeceMapper demandeEspeceMapper;
//
//    @Autowired
//    private EntityManager em;
//
//    @Autowired
//    private MockMvc restDemandeEspeceMockMvc;
//
//    private DemandeEspece demandeEspece;
//
//    /**
//     * Create an entity for this test.
//     *
//     * This is a static method, as tests for other entities might also need it,
//     * if they test an entity which requires the current entity.
//     */
//    public static DemandeEspece createEntity(EntityManager em) {
//        DemandeEspece demandeEspece = new DemandeEspece()
//            .montant(DEFAULT_MONTANT)
//            .motif(DEFAULT_MOTIF)
//            .beneficiaireId(DEFAULT_BENEFICIAIRE_ID)
//            .workOrderId(DEFAULT_WORK_ORDER_ID)
//            .statut(DEFAULT_STATUT)
//            .date(DEFAULT_DATE);
//        return demandeEspece;
//    }
//
//    /**
//     * Create an updated entity for this test.
//     *
//     * This is a static method, as tests for other entities might also need it,
//     * if they test an entity which requires the current entity.
//     */
//    public static DemandeEspece createUpdatedEntity(EntityManager em) {
//        DemandeEspece demandeEspece = new DemandeEspece()
//            .montant(UPDATED_MONTANT)
//            .motif(UPDATED_MOTIF)
//            .beneficiaireId(UPDATED_BENEFICIAIRE_ID)
//            .workOrderId(UPDATED_WORK_ORDER_ID)
//            .statut(UPDATED_STATUT)
//            .date(UPDATED_DATE);
//        return demandeEspece;
//    }
//
//    @BeforeEach
//    public void initTest() {
//        demandeEspece = createEntity(em);
//    }
//
//    @Test
//    @Transactional
//    void createDemandeEspece() throws Exception {
//        int databaseSizeBeforeCreate = demandeEspeceRepository.findAll().size();
//        // Create the DemandeEspece
//        DemandeEspeceDTO demandeEspeceDTO = demandeEspeceMapper.toDto(demandeEspece);
//        restDemandeEspeceMockMvc
//            .perform(
//                post(ENTITY_API_URL)
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(demandeEspeceDTO))
//            )
//            .andExpect(status().isCreated());
//
//        // Validate the DemandeEspece in the database
//        List<DemandeEspece> demandeEspeceList = demandeEspeceRepository.findAll();
//        assertThat(demandeEspeceList).hasSize(databaseSizeBeforeCreate + 1);
//        DemandeEspece testDemandeEspece = demandeEspeceList.get(demandeEspeceList.size() - 1);
//        assertThat(testDemandeEspece.getMontant()).isEqualByComparingTo(DEFAULT_MONTANT);
//        assertThat(testDemandeEspece.getMotif()).isEqualTo(DEFAULT_MOTIF);
//        assertThat(testDemandeEspece.getBeneficiaireId()).isEqualTo(DEFAULT_BENEFICIAIRE_ID);
//        assertThat(testDemandeEspece.getWorkOrderId()).isEqualTo(DEFAULT_WORK_ORDER_ID);
//        assertThat(testDemandeEspece.getStatut()).isEqualTo(DEFAULT_STATUT);
//        assertThat(testDemandeEspece.getDate()).isEqualTo(DEFAULT_DATE);
//    }
//
//    @Test
//    @Transactional
//    void createDemandeEspeceWithExistingId() throws Exception {
//        // Create the DemandeEspece with an existing ID
//        demandeEspece.setId(1L);
//        DemandeEspeceDTO demandeEspeceDTO = demandeEspeceMapper.toDto(demandeEspece);
//
//        int databaseSizeBeforeCreate = demandeEspeceRepository.findAll().size();
//
//        // An entity with an existing ID cannot be created, so this API call must fail
//        restDemandeEspeceMockMvc
//            .perform(
//                post(ENTITY_API_URL)
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(demandeEspeceDTO))
//            )
//            .andExpect(status().isBadRequest());
//
//        // Validate the DemandeEspece in the database
//        List<DemandeEspece> demandeEspeceList = demandeEspeceRepository.findAll();
//        assertThat(demandeEspeceList).hasSize(databaseSizeBeforeCreate);
//    }
//
//    @Test
//    @Transactional
//    void checkBeneficiaireIdIsRequired() throws Exception {
//        int databaseSizeBeforeTest = demandeEspeceRepository.findAll().size();
//        // set the field null
//        demandeEspece.setBeneficiaireId(null);
//
//        // Create the DemandeEspece, which fails.
//        DemandeEspeceDTO demandeEspeceDTO = demandeEspeceMapper.toDto(demandeEspece);
//
//        restDemandeEspeceMockMvc
//            .perform(
//                post(ENTITY_API_URL)
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(demandeEspeceDTO))
//            )
//            .andExpect(status().isBadRequest());
//
//        List<DemandeEspece> demandeEspeceList = demandeEspeceRepository.findAll();
//        assertThat(demandeEspeceList).hasSize(databaseSizeBeforeTest);
//    }
//
//    @Test
//    @Transactional
//    void checkWorkOrderIdIsRequired() throws Exception {
//        int databaseSizeBeforeTest = demandeEspeceRepository.findAll().size();
//        // set the field null
//        demandeEspece.setWorkOrderId(null);
//
//        // Create the DemandeEspece, which fails.
//        DemandeEspeceDTO demandeEspeceDTO = demandeEspeceMapper.toDto(demandeEspece);
//
//        restDemandeEspeceMockMvc
//            .perform(
//                post(ENTITY_API_URL)
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(demandeEspeceDTO))
//            )
//            .andExpect(status().isBadRequest());
//
//        List<DemandeEspece> demandeEspeceList = demandeEspeceRepository.findAll();
//        assertThat(demandeEspeceList).hasSize(databaseSizeBeforeTest);
//    }
//
//    @Test
//    @Transactional
//    void getAllDemandeEspeces() throws Exception {
//        // Initialize the database
//        demandeEspeceRepository.saveAndFlush(demandeEspece);
//
//        // Get all the demandeEspeceList
//        restDemandeEspeceMockMvc
//            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
//            .andExpect(status().isOk())
//            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
//            .andExpect(jsonPath("$.[*].id").value(hasItem(demandeEspece.getId().intValue())))
//            .andExpect(jsonPath("$.[*].montant").value(hasItem(sameNumber(DEFAULT_MONTANT))))
//            .andExpect(jsonPath("$.[*].motif").value(hasItem(DEFAULT_MOTIF)))
//            .andExpect(jsonPath("$.[*].beneficiaireId").value(hasItem(DEFAULT_BENEFICIAIRE_ID.intValue())))
//            .andExpect(jsonPath("$.[*].workOrderId").value(hasItem(DEFAULT_WORK_ORDER_ID.intValue())))
//            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT)))
//            .andExpect(jsonPath("$.[*].date").value(hasItem(sameInstant(DEFAULT_DATE))));
//    }
//
//    @Test
//    @Transactional
//    void getDemandeEspece() throws Exception {
//        // Initialize the database
//        demandeEspeceRepository.saveAndFlush(demandeEspece);
//
//        // Get the demandeEspece
//        restDemandeEspeceMockMvc
//            .perform(get(ENTITY_API_URL_ID, demandeEspece.getId()))
//            .andExpect(status().isOk())
//            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
//            .andExpect(jsonPath("$.id").value(demandeEspece.getId().intValue()))
//            .andExpect(jsonPath("$.montant").value(sameNumber(DEFAULT_MONTANT)))
//            .andExpect(jsonPath("$.motif").value(DEFAULT_MOTIF))
//            .andExpect(jsonPath("$.beneficiaireId").value(DEFAULT_BENEFICIAIRE_ID.intValue()))
//            .andExpect(jsonPath("$.workOrderId").value(DEFAULT_WORK_ORDER_ID.intValue()))
//            .andExpect(jsonPath("$.statut").value(DEFAULT_STATUT))
//            .andExpect(jsonPath("$.date").value(sameInstant(DEFAULT_DATE)));
//    }
//
//    @Test
//    @Transactional
//    void getNonExistingDemandeEspece() throws Exception {
//        // Get the demandeEspece
//        restDemandeEspeceMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
//    }
//
//    @Test
//    @Transactional
//    void putNewDemandeEspece() throws Exception {
//        // Initialize the database
//        demandeEspeceRepository.saveAndFlush(demandeEspece);
//
//        int databaseSizeBeforeUpdate = demandeEspeceRepository.findAll().size();
//
//        // Update the demandeEspece
//        DemandeEspece updatedDemandeEspece = demandeEspeceRepository.findById(demandeEspece.getId()).get();
//        // Disconnect from session so that the updates on updatedDemandeEspece are not directly saved in db
//        em.detach(updatedDemandeEspece);
//        updatedDemandeEspece
//            .montant(UPDATED_MONTANT)
//            .motif(UPDATED_MOTIF)
//            .beneficiaireId(UPDATED_BENEFICIAIRE_ID)
//            .workOrderId(UPDATED_WORK_ORDER_ID)
//            .statut(UPDATED_STATUT)
//            .date(UPDATED_DATE);
//        DemandeEspeceDTO demandeEspeceDTO = demandeEspeceMapper.toDto(updatedDemandeEspece);
//
//        restDemandeEspeceMockMvc
//            .perform(
//                put(ENTITY_API_URL_ID, demandeEspeceDTO.getId())
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(demandeEspeceDTO))
//            )
//            .andExpect(status().isOk());
//
//        // Validate the DemandeEspece in the database
//        List<DemandeEspece> demandeEspeceList = demandeEspeceRepository.findAll();
//        assertThat(demandeEspeceList).hasSize(databaseSizeBeforeUpdate);
//        DemandeEspece testDemandeEspece = demandeEspeceList.get(demandeEspeceList.size() - 1);
//        assertThat(testDemandeEspece.getMontant()).isEqualTo(UPDATED_MONTANT);
//        assertThat(testDemandeEspece.getMotif()).isEqualTo(UPDATED_MOTIF);
//        assertThat(testDemandeEspece.getBeneficiaireId()).isEqualTo(UPDATED_BENEFICIAIRE_ID);
//        assertThat(testDemandeEspece.getWorkOrderId()).isEqualTo(UPDATED_WORK_ORDER_ID);
//        assertThat(testDemandeEspece.getStatut()).isEqualTo(UPDATED_STATUT);
//        assertThat(testDemandeEspece.getDate()).isEqualTo(UPDATED_DATE);
//    }
//
//    @Test
//    @Transactional
//    void putNonExistingDemandeEspece() throws Exception {
//        int databaseSizeBeforeUpdate = demandeEspeceRepository.findAll().size();
//        demandeEspece.setId(count.incrementAndGet());
//
//        // Create the DemandeEspece
//        DemandeEspeceDTO demandeEspeceDTO = demandeEspeceMapper.toDto(demandeEspece);
//
//        // If the entity doesn't have an ID, it will throw BadRequestAlertException
//        restDemandeEspeceMockMvc
//            .perform(
//                put(ENTITY_API_URL_ID, demandeEspeceDTO.getId())
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(demandeEspeceDTO))
//            )
//            .andExpect(status().isBadRequest());
//
//        // Validate the DemandeEspece in the database
//        List<DemandeEspece> demandeEspeceList = demandeEspeceRepository.findAll();
//        assertThat(demandeEspeceList).hasSize(databaseSizeBeforeUpdate);
//    }
//
//    @Test
//    @Transactional
//    void putWithIdMismatchDemandeEspece() throws Exception {
//        int databaseSizeBeforeUpdate = demandeEspeceRepository.findAll().size();
//        demandeEspece.setId(count.incrementAndGet());
//
//        // Create the DemandeEspece
//        DemandeEspeceDTO demandeEspeceDTO = demandeEspeceMapper.toDto(demandeEspece);
//
//        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
//        restDemandeEspeceMockMvc
//            .perform(
//                put(ENTITY_API_URL_ID, count.incrementAndGet())
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(demandeEspeceDTO))
//            )
//            .andExpect(status().isBadRequest());
//
//        // Validate the DemandeEspece in the database
//        List<DemandeEspece> demandeEspeceList = demandeEspeceRepository.findAll();
//        assertThat(demandeEspeceList).hasSize(databaseSizeBeforeUpdate);
//    }
//
//    @Test
//    @Transactional
//    void putWithMissingIdPathParamDemandeEspece() throws Exception {
//        int databaseSizeBeforeUpdate = demandeEspeceRepository.findAll().size();
//        demandeEspece.setId(count.incrementAndGet());
//
//        // Create the DemandeEspece
//        DemandeEspeceDTO demandeEspeceDTO = demandeEspeceMapper.toDto(demandeEspece);
//
//        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
//        restDemandeEspeceMockMvc
//            .perform(
//                put(ENTITY_API_URL)
//                    .with(csrf())
//                    .contentType(MediaType.APPLICATION_JSON)
//                    .content(TestUtil.convertObjectToJsonBytes(demandeEspeceDTO))
//            )
//            .andExpect(status().isMethodNotAllowed());
//
//        // Validate the DemandeEspece in the database
//        List<DemandeEspece> demandeEspeceList = demandeEspeceRepository.findAll();
//        assertThat(demandeEspeceList).hasSize(databaseSizeBeforeUpdate);
//    }
//
//    @Test
//    @Transactional
//    void partialUpdateDemandeEspeceWithPatch() throws Exception {
//        // Initialize the database
//        demandeEspeceRepository.saveAndFlush(demandeEspece);
//
//        int databaseSizeBeforeUpdate = demandeEspeceRepository.findAll().size();
//
//        // Update the demandeEspece using partial update
//        DemandeEspece partialUpdatedDemandeEspece = new DemandeEspece();
//        partialUpdatedDemandeEspece.setId(demandeEspece.getId());
//
//        partialUpdatedDemandeEspece
//            .montant(UPDATED_MONTANT)
//            .motif(UPDATED_MOTIF)
//            .beneficiaireId(UPDATED_BENEFICIAIRE_ID)
//            .workOrderId(UPDATED_WORK_ORDER_ID)
//            .date(UPDATED_DATE);
//
//        restDemandeEspeceMockMvc
//            .perform(
//                patch(ENTITY_API_URL_ID, partialUpdatedDemandeEspece.getId())
//                    .with(csrf())
//                    .contentType("application/merge-patch+json")
//                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedDemandeEspece))
//            )
//            .andExpect(status().isOk());
//
//        // Validate the DemandeEspece in the database
//        List<DemandeEspece> demandeEspeceList = demandeEspeceRepository.findAll();
//        assertThat(demandeEspeceList).hasSize(databaseSizeBeforeUpdate);
//        DemandeEspece testDemandeEspece = demandeEspeceList.get(demandeEspeceList.size() - 1);
//        assertThat(testDemandeEspece.getMontant()).isEqualByComparingTo(UPDATED_MONTANT);
//        assertThat(testDemandeEspece.getMotif()).isEqualTo(UPDATED_MOTIF);
//        assertThat(testDemandeEspece.getBeneficiaireId()).isEqualTo(UPDATED_BENEFICIAIRE_ID);
//        assertThat(testDemandeEspece.getWorkOrderId()).isEqualTo(UPDATED_WORK_ORDER_ID);
//        assertThat(testDemandeEspece.getStatut()).isEqualTo(DEFAULT_STATUT);
//        assertThat(testDemandeEspece.getDate()).isEqualTo(UPDATED_DATE);
//    }
//
//    @Test
//    @Transactional
//    void fullUpdateDemandeEspeceWithPatch() throws Exception {
//        // Initialize the database
//        demandeEspeceRepository.saveAndFlush(demandeEspece);
//
//        int databaseSizeBeforeUpdate = demandeEspeceRepository.findAll().size();
//
//        // Update the demandeEspece using partial update
//        DemandeEspece partialUpdatedDemandeEspece = new DemandeEspece();
//        partialUpdatedDemandeEspece.setId(demandeEspece.getId());
//
//        partialUpdatedDemandeEspece
//            .montant(UPDATED_MONTANT)
//            .motif(UPDATED_MOTIF)
//            .beneficiaireId(UPDATED_BENEFICIAIRE_ID)
//            .workOrderId(UPDATED_WORK_ORDER_ID)
//            .statut(UPDATED_STATUT)
//            .date(UPDATED_DATE);
//
//        restDemandeEspeceMockMvc
//            .perform(
//                patch(ENTITY_API_URL_ID, partialUpdatedDemandeEspece.getId())
//                    .with(csrf())
//                    .contentType("application/merge-patch+json")
//                    .content(TestUtil.convertObjectToJsonBytes(partialUpdatedDemandeEspece))
//            )
//            .andExpect(status().isOk());
//
//        // Validate the DemandeEspece in the database
//        List<DemandeEspece> demandeEspeceList = demandeEspeceRepository.findAll();
//        assertThat(demandeEspeceList).hasSize(databaseSizeBeforeUpdate);
//        DemandeEspece testDemandeEspece = demandeEspeceList.get(demandeEspeceList.size() - 1);
//        assertThat(testDemandeEspece.getMontant()).isEqualByComparingTo(UPDATED_MONTANT);
//        assertThat(testDemandeEspece.getMotif()).isEqualTo(UPDATED_MOTIF);
//        assertThat(testDemandeEspece.getBeneficiaireId()).isEqualTo(UPDATED_BENEFICIAIRE_ID);
//        assertThat(testDemandeEspece.getWorkOrderId()).isEqualTo(UPDATED_WORK_ORDER_ID);
//        assertThat(testDemandeEspece.getStatut()).isEqualTo(UPDATED_STATUT);
//        assertThat(testDemandeEspece.getDate()).isEqualTo(UPDATED_DATE);
//    }
//
//    @Test
//    @Transactional
//    void patchNonExistingDemandeEspece() throws Exception {
//        int databaseSizeBeforeUpdate = demandeEspeceRepository.findAll().size();
//        demandeEspece.setId(count.incrementAndGet());
//
//        // Create the DemandeEspece
//        DemandeEspeceDTO demandeEspeceDTO = demandeEspeceMapper.toDto(demandeEspece);
//
//        // If the entity doesn't have an ID, it will throw BadRequestAlertException
//        restDemandeEspeceMockMvc
//            .perform(
//                patch(ENTITY_API_URL_ID, demandeEspeceDTO.getId())
//                    .with(csrf())
//                    .contentType("application/merge-patch+json")
//                    .content(TestUtil.convertObjectToJsonBytes(demandeEspeceDTO))
//            )
//            .andExpect(status().isBadRequest());
//
//        // Validate the DemandeEspece in the database
//        List<DemandeEspece> demandeEspeceList = demandeEspeceRepository.findAll();
//        assertThat(demandeEspeceList).hasSize(databaseSizeBeforeUpdate);
//    }
//
//    @Test
//    @Transactional
//    void patchWithIdMismatchDemandeEspece() throws Exception {
//        int databaseSizeBeforeUpdate = demandeEspeceRepository.findAll().size();
//        demandeEspece.setId(count.incrementAndGet());
//
//        // Create the DemandeEspece
//        DemandeEspeceDTO demandeEspeceDTO = demandeEspeceMapper.toDto(demandeEspece);
//
//        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
//        restDemandeEspeceMockMvc
//            .perform(
//                patch(ENTITY_API_URL_ID, count.incrementAndGet())
//                    .with(csrf())
//                    .contentType("application/merge-patch+json")
//                    .content(TestUtil.convertObjectToJsonBytes(demandeEspeceDTO))
//            )
//            .andExpect(status().isBadRequest());
//
//        // Validate the DemandeEspece in the database
//        List<DemandeEspece> demandeEspeceList = demandeEspeceRepository.findAll();
//        assertThat(demandeEspeceList).hasSize(databaseSizeBeforeUpdate);
//    }
//
//    @Test
//    @Transactional
//    void patchWithMissingIdPathParamDemandeEspece() throws Exception {
//        int databaseSizeBeforeUpdate = demandeEspeceRepository.findAll().size();
//        demandeEspece.setId(count.incrementAndGet());
//
//        // Create the DemandeEspece
//        DemandeEspeceDTO demandeEspeceDTO = demandeEspeceMapper.toDto(demandeEspece);
//
//        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
//        restDemandeEspeceMockMvc
//            .perform(
//                patch(ENTITY_API_URL)
//                    .with(csrf())
//                    .contentType("application/merge-patch+json")
//                    .content(TestUtil.convertObjectToJsonBytes(demandeEspeceDTO))
//            )
//            .andExpect(status().isMethodNotAllowed());
//
//        // Validate the DemandeEspece in the database
//        List<DemandeEspece> demandeEspeceList = demandeEspeceRepository.findAll();
//        assertThat(demandeEspeceList).hasSize(databaseSizeBeforeUpdate);
//    }
//
//    @Test
//    @Transactional
//    void deleteDemandeEspece() throws Exception {
//        // Initialize the database
//        demandeEspeceRepository.saveAndFlush(demandeEspece);
//
//        int databaseSizeBeforeDelete = demandeEspeceRepository.findAll().size();
//
//        // Delete the demandeEspece
//        restDemandeEspeceMockMvc
//            .perform(delete(ENTITY_API_URL_ID, demandeEspece.getId()).with(csrf()).accept(MediaType.APPLICATION_JSON))
//            .andExpect(status().isNoContent());
//
//        // Validate the database contains one less item
//        List<DemandeEspece> demandeEspeceList = demandeEspeceRepository.findAll();
//        assertThat(demandeEspeceList).hasSize(databaseSizeBeforeDelete - 1);
//    }
//}
