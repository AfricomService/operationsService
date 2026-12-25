package com.gpm.operations.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.gpm.operations.domain.DemandeEspece;
import com.gpm.operations.domain.DepenseDiverse;
import com.gpm.operations.domain.Mission;
import com.gpm.operations.domain.ParametrageDeplacement;
import com.gpm.operations.domain.ParametreWO;
import com.gpm.operations.domain.WoArticles;
import com.gpm.operations.domain.WorkOrderPhaseOt;
import com.gpm.operations.domain.WorkOrderRessource;
import com.gpm.operations.domain.WorkOrderTechniciens;
import com.gpm.operations.domain.WorkOrderVehicule;
import com.gpm.operations.repository.DemandeEspeceRepository;
import com.gpm.operations.repository.DepenseDiverseRepository;
import com.gpm.operations.repository.MissionRepository;
import com.gpm.operations.repository.ParametrageDeplacementRepository;
import com.gpm.operations.repository.ParametreWORepository;
import com.gpm.operations.repository.WoArticlesRepository;
import com.gpm.operations.repository.WorkOrderPhaseOtRepository;
import com.gpm.operations.repository.WorkOrderRessourceRepository;
import com.gpm.operations.repository.WorkOrderTechniciensRepository;
import com.gpm.operations.repository.WorkOrderVehiculeRepository;
import com.gpm.operations.service.dto.WoArticlesDTO;
import com.gpm.operations.service.dto.WorkOrderBundleDTO;
import com.gpm.operations.service.dto.WorkOrderDTO;
import com.gpm.operations.service.mapper.DemandeEspeceMapper;
import com.gpm.operations.service.mapper.DepenseDiverseMapper;
import com.gpm.operations.service.mapper.MissionMapper;
import com.gpm.operations.service.mapper.ParametrageDeplacementMapper;
import com.gpm.operations.service.mapper.ParametreWOMapper;
import com.gpm.operations.service.mapper.WoArticlesMapper;
import com.gpm.operations.service.mapper.WorkOrderPhaseOtMapper;
import com.gpm.operations.service.mapper.WorkOrderRessourceMapper;
import com.gpm.operations.service.mapper.WorkOrderTechniciensMapper;
import com.gpm.operations.service.mapper.WorkOrderVehiculeMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class WorkOrderBundleServiceTest {

    @Mock
    private WorkOrderService workOrderService;

    @Mock
    private WorkOrderPhaseOtRepository workOrderPhaseOtRepository;

    @Mock
    private WorkOrderPhaseOtMapper workOrderPhaseOtMapper;

    @Mock
    private WorkOrderTechniciensRepository workOrderTechniciensRepository;

    @Mock
    private WorkOrderTechniciensMapper workOrderTechniciensMapper;

    @Mock
    private WorkOrderVehiculeRepository workOrderVehiculeRepository;

    @Mock
    private WorkOrderVehiculeMapper workOrderVehiculeMapper;

    @Mock
    private WorkOrderRessourceRepository workOrderRessourceRepository;

    @Mock
    private WorkOrderRessourceMapper workOrderRessourceMapper;

    @Mock
    private WoArticlesRepository woArticlesRepository;

    @Mock
    private WoArticlesMapper woArticlesMapper;

    @Mock
    private MissionRepository missionRepository;

    @Mock
    private MissionMapper missionMapper;

    @Mock
    private ParametrageDeplacementRepository parametrageDeplacementRepository;

    @Mock
    private ParametrageDeplacementMapper parametrageDeplacementMapper;

    @Mock
    private ParametreWORepository parametreWORepository;

    @Mock
    private ParametreWOMapper parametreWOMapper;

    @Mock
    private DemandeEspeceRepository demandeEspeceRepository;

    @Mock
    private DemandeEspeceMapper demandeEspeceMapper;

    @Mock
    private DepenseDiverseRepository depenseDiverseRepository;

    @Mock
    private DepenseDiverseMapper depenseDiverseMapper;

    private WorkOrderBundleService bundleService;

    @BeforeEach
    void setUp() {
        bundleService = new WorkOrderBundleService(
            workOrderService,
            workOrderPhaseOtRepository,
            workOrderPhaseOtMapper,
            workOrderTechniciensRepository,
            workOrderTechniciensMapper,
            workOrderVehiculeRepository,
            workOrderVehiculeMapper,
            workOrderRessourceRepository,
            workOrderRessourceMapper,
            woArticlesRepository,
            woArticlesMapper,
            missionRepository,
            missionMapper,
            parametrageDeplacementRepository,
            parametrageDeplacementMapper,
            parametreWORepository,
            parametreWOMapper,
            demandeEspeceRepository,
            demandeEspeceMapper,
            depenseDiverseRepository,
            depenseDiverseMapper
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getBundle_masksPricesWhenMissingAuthority_andExcludesCashForRoleClient() {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("client1", "pwd", List.of(new SimpleGrantedAuthority("ROLE_CLIENT")))
        );

        WorkOrderDTO woDto = new WorkOrderDTO();
        woDto.setId(42L);
        when(workOrderService.findOne(42L)).thenReturn(Optional.of(woDto));

        WoArticles articleEntity = new WoArticles();
        articleEntity.setId(1L);
        WoArticlesDTO articleDto = new WoArticlesDTO();
        articleDto.setId(1L);
        articleDto.setPrixArticle(new BigDecimal("100.00"));
        articleDto.setPrixArticleHT(new BigDecimal("85.00"));

        when(workOrderPhaseOtRepository.findByWorkOrderId(42L)).thenReturn(List.<WorkOrderPhaseOt>of());
        when(workOrderTechniciensRepository.findByWorkOrderId(42L)).thenReturn(List.<WorkOrderTechniciens>of());
        when(workOrderVehiculeRepository.findByWorkOrderId(42L)).thenReturn(List.<WorkOrderVehicule>of());
        when(workOrderRessourceRepository.findByWorkOrderId(42L)).thenReturn(List.<WorkOrderRessource>of());
        when(woArticlesRepository.findAllByWoId(42L)).thenReturn(List.of(articleEntity));
        when(woArticlesMapper.toDto(articleEntity)).thenReturn(articleDto);
        when(missionRepository.findByWorkorderId(42L)).thenReturn(List.<Mission>of());
        when(parametrageDeplacementRepository.findByWorkOrderIdOrderByDateAsc(42L)).thenReturn(List.<ParametrageDeplacement>of());
        when(parametreWORepository.findAll()).thenReturn(List.<ParametreWO>of());

        Optional<WorkOrderBundleDTO> result = bundleService.getBundle(42L);

        assertThat(result).isPresent();
        WorkOrderBundleDTO bundle = result.orElseThrow();
        assertThat(bundle.getWoArticles()).hasSize(1);
        assertThat(bundle.getWoArticles().get(0).getPrixArticle()).isNull();
        assertThat(bundle.getWoArticles().get(0).getPrixArticleHT()).isNull();
        assertThat(bundle.getDemandesEspece()).isEmpty();
        assertThat(bundle.getDepensesDiverses()).isEmpty();
        verifyNoInteractions(demandeEspeceRepository, depenseDiverseRepository);
    }

    @Test
    void getBundle_returnsCashListsWhenNotRoleClient() {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("user1", "pwd", List.of(new SimpleGrantedAuthority("ROLE_USER")))
        );

        WorkOrderDTO woDto = new WorkOrderDTO();
        woDto.setId(99L);
        when(workOrderService.findOne(99L)).thenReturn(Optional.of(woDto));
        when(workOrderPhaseOtRepository.findByWorkOrderId(99L)).thenReturn(List.<WorkOrderPhaseOt>of());
        when(workOrderTechniciensRepository.findByWorkOrderId(99L)).thenReturn(List.<WorkOrderTechniciens>of());
        when(workOrderVehiculeRepository.findByWorkOrderId(99L)).thenReturn(List.<WorkOrderVehicule>of());
        when(workOrderRessourceRepository.findByWorkOrderId(99L)).thenReturn(List.<WorkOrderRessource>of());
        when(woArticlesRepository.findAllByWoId(99L)).thenReturn(List.of());
        when(missionRepository.findByWorkorderId(99L)).thenReturn(List.<Mission>of());
        when(parametrageDeplacementRepository.findByWorkOrderIdOrderByDateAsc(99L)).thenReturn(List.<ParametrageDeplacement>of());
        when(parametreWORepository.findAll()).thenReturn(List.<ParametreWO>of());
        when(demandeEspeceRepository.findByWorkOrderIdAndStatutNotOrderByDateDesc(99L, "ANNULE")).thenReturn(List.<DemandeEspece>of());
        when(depenseDiverseRepository.findByWorkOrderIdAndStatutNotOrderByDateDesc(99L, "ANNULE")).thenReturn(List.<DepenseDiverse>of());

        Optional<WorkOrderBundleDTO> result = bundleService.getBundle(99L);

        assertThat(result).isPresent();
        verify(demandeEspeceRepository).findByWorkOrderIdAndStatutNotOrderByDateDesc(99L, "ANNULE");
        verify(depenseDiverseRepository).findByWorkOrderIdAndStatutNotOrderByDateDesc(99L, "ANNULE");
    }
}
