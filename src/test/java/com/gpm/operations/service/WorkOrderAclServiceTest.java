package com.gpm.operations.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.gpm.operations.client.FinanceRestClient;
import com.gpm.operations.client.UserContactRestClient;
import com.gpm.operations.domain.WorkOrder;
import com.gpm.operations.domain.WorkOrderTechniciens;
import com.gpm.operations.domain.enumeration.AclPermission;
import com.gpm.operations.domain.enumeration.StatutWO;
import com.gpm.operations.repository.WorkOrderTechniciensRepository;
import com.gpm.operations.security.AuthoritiesConstants;
import com.gpm.operations.service.dto.AffaireAclInfoDTO;
import com.gpm.operations.service.dto.AutreResponsableDTO;
import com.gpm.operations.service.dto.WoArticlesDTO;
import com.gpm.operations.service.mapper.WoArticlesMapper;
import com.gpm.operations.repository.WoArticlesRepository;
import com.gpm.operations.domain.WoArticles;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class WorkOrderAclServiceTest {

    @Mock
    private AclUtilService aclUtilService;

    @Mock
    private UserContactRestClient userContactRestClient;

    @Mock
    private FinanceRestClient financeRestClient;

    @Mock
    private WorkOrderTechniciensRepository workOrderTechniciensRepository;

    @Mock
    private WoArticlesRepository woArticlesRepository;

    @Mock
    private WoArticlesMapper woArticlesMapper;

    private WorkOrderAclService workOrderAclService;

    @BeforeEach
    void setUp() {
        workOrderAclService = new WorkOrderAclService(
            aclUtilService,
            userContactRestClient,
            financeRestClient,
            workOrderTechniciensRepository
        );
    }

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    private void authenticate(String login, String... roles) {
        List<SimpleGrantedAuthority> authorities = java.util.Arrays.stream(roles)
            .map(SimpleGrantedAuthority::new)
            .collect(java.util.stream.Collectors.toList());
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(login, "token", authorities));
    }

    private WorkOrder sampleWorkOrder() {
        WorkOrder wo = new WorkOrder();
        wo.setId(42L);
        wo.setClientId(100L);
        wo.setAffaireId(200L);
        wo.setOtExterneId(300L);
        wo.setBonCommandeId(400L);
        wo.setResponsableId(10L);
        wo.setValideur(20L);
        wo.setCoordinateur(30L);
        wo.setCreatedBy("JobCreatorUser");
        wo.setStatut(StatutWO.Creation);

        AffaireAclInfoDTO affaireInfo = new AffaireAclInfoDTO();
        affaireInfo.setSocieteId(5L);
        affaireInfo.setClientId(100L);
        affaireInfo.setResponsableProjetUserLogin("RespProjet");
        lenient().when(userContactRestClient.getAffaireAclInfo(200L)).thenReturn(affaireInfo);

        lenient().when(userContactRestClient.getMatriculeByContactSocieteId(10L)).thenReturn("RespMission");
        lenient().when(userContactRestClient.getMatriculeByContactSocieteId(20L)).thenReturn("ValideurUser");
        lenient().when(userContactRestClient.getMatriculeByContactSocieteId(30L)).thenReturn("CoordUser");

        lenient().when(userContactRestClient.getMatriculesToGrantPermission("MANAGER", 5L)).thenReturn(List.of("ManagerUser"));
        lenient().when(userContactRestClient.getMatriculesToGrantPermission("LOGISTIQUE", 5L)).thenReturn(List.of("LogistiqueUser"));
        lenient().when(userContactRestClient.getMatriculesToGrantPermission("TECHNIQUE", 5L)).thenReturn(List.of("TechCompanyUser"));
        lenient().when(userContactRestClient.getMatriculesToGrantPermission("ACHAT", 5L)).thenReturn(List.of("AchatUser"));

        AutreResponsableDTO otResp = new AutreResponsableDTO();
        otResp.setContactSocieteId(51L);
        lenient().when(financeRestClient.getOtExterneAutresResponsables(300L)).thenReturn(List.of(otResp));

        AutreResponsableDTO bcResp = new AutreResponsableDTO();
        bcResp.setContactSocieteId(52L);
        lenient().when(financeRestClient.getBonCommandeAutresResponsables(400L)).thenReturn(List.of(bcResp));

        lenient()
            .when(userContactRestClient.getMatriculesByContactSocieteIds(argThat(ids -> ids != null && ids.contains(51L))))
            .thenReturn(List.of("AutreRespOt", "AutreRespBc"));

        lenient().when(userContactRestClient.getClientContactLogins(100L)).thenReturn(List.of("c-0001-26-002"));

        WorkOrderTechniciens tech = new WorkOrderTechniciens().workOrderId(42L).contactSocieteId(61L);
        lenient().when(workOrderTechniciensRepository.findByWorkOrderId(42L)).thenReturn(List.of(tech));
        lenient()
            .when(userContactRestClient.getMatriculesByContactSocieteIds(eq(List.of(61L))))
            .thenReturn(List.of("WoTechUser"));

        return wo;
    }

    @Test
    void creationAclShouldGrantAuthorsWriteAndReadersReadWithoutDirectionTechnique() {
        WorkOrder wo = sampleWorkOrder();
        workOrderAclService.applyAclForState(wo, StatutWO.Creation);

        verify(aclUtilService).makeReadOnlyForAll("WORKORDER", 42L);
        for (String author : List.of("jobcreatoruser", "respprojet", "respmission", "valideuruser", "coorduser")) {
            verify(aclUtilService).grantOwner("WORKORDER", 42L, author);
        }
        for (String reader : List.of("manageruser", "logistiqueuser", "autrerespot", "autrerespbc")) {
            verify(aclUtilService).grantToUser("WORKORDER", 42L, reader, AclPermission.READ);
        }
        verify(aclUtilService, never()).grantToUser(eq("WORKORDER"), eq(42L), eq("c-0001-26-002"), any());
        verify(aclUtilService, never()).grantToUser(eq("WORKORDER"), eq(42L), eq("achatuser"), any());
    }

    @Test
    void executionTravauxAclShouldGrantClientTechCompanyWoTechsAndAchatRead() {
        WorkOrder wo = sampleWorkOrder();
        workOrderAclService.applyAclForState(wo, StatutWO.ExecutionTravaux);

        for (String author : List.of("jobcreatoruser", "respprojet", "respmission", "valideuruser", "coorduser")) {
            verify(aclUtilService).grantOwner("WORKORDER", 42L, author);
        }
        for (String reader : List.of("techcompanyuser", "c-0001-26-002", "wotechuser", "achatuser", "manageruser", "logistiqueuser")) {
            verify(aclUtilService).grantToUser("WORKORDER", 42L, reader, AclPermission.READ);
        }
    }

    @Test
    void verificationWoAclShouldGiveWriteOnlyToValideurAndCoordinateur() {
        WorkOrder wo = sampleWorkOrder();
        workOrderAclService.applyAclForState(wo, StatutWO.VerificationWO);

        verify(aclUtilService).makeReadOnlyForAll("WORKORDER", 42L);
        verify(aclUtilService).grantOwner("WORKORDER", 42L, "valideuruser");
        verify(aclUtilService).grantOwner("WORKORDER", 42L, "coorduser");
        verify(aclUtilService, never()).grantOwner("WORKORDER", 42L, "jobcreatoruser");
        verify(aclUtilService, never()).grantOwner("WORKORDER", 42L, "respprojet");
        verify(aclUtilService, never()).grantOwner("WORKORDER", 42L, "respmission");
        verify(aclUtilService).grantToUser("WORKORDER", 42L, "jobcreatoruser", AclPermission.READ);
    }

    @Test
    void validationRessourcesAclShouldGiveWriteToLogistique() {
        WorkOrder wo = sampleWorkOrder();
        workOrderAclService.applyAclForState(wo, StatutWO.ValidationRessources);

        verify(aclUtilService).makeReadOnlyForAll("WORKORDER", 42L);
        verify(aclUtilService).grantOwner("WORKORDER", 42L, "logistiqueuser");
        verify(aclUtilService, never()).grantOwner("WORKORDER", 42L, "valideuruser");
        verify(aclUtilService).grantToUser("WORKORDER", 42L, "manageruser", AclPermission.READ);
        verify(aclUtilService).grantToUser("WORKORDER", 42L, "c-0001-26-002", AclPermission.READ);
    }

    @Test
    void facturationAclShouldGiveWriteToAchat() {
        WorkOrder wo = sampleWorkOrder();
        workOrderAclService.applyAclForState(wo, StatutWO.Facturation);

        verify(aclUtilService).makeReadOnlyForAll("WORKORDER", 42L);
        verify(aclUtilService).grantOwner("WORKORDER", 42L, "achatuser");
        verify(aclUtilService, never()).grantOwner("WORKORDER", 42L, "logistiqueuser");
        verify(aclUtilService).grantToUser("WORKORDER", 42L, "logistiqueuser", AclPermission.READ);
    }

    @Test
    void finAndAnnuleShouldDowngradeEveryoneToReadOnly() {
        WorkOrder wo = sampleWorkOrder();
        workOrderAclService.applyAclForState(wo, StatutWO.Fin);

        verify(aclUtilService).makeReadOnlyForAll("WORKORDER", 42L);
        verify(aclUtilService, never()).grantOwner(anyString(), anyLong(), anyString());

        clearInvocations(aclUtilService);
        workOrderAclService.applyAclForState(wo, StatutWO.Annule);
        verify(aclUtilService).makeReadOnlyForAll("WORKORDER", 42L);
        verify(aclUtilService, never()).grantOwner(anyString(), anyLong(), anyString());
    }

    @Test
    void assertReadAndWriteShouldBypassForAdminOnly() {
        authenticate("unauthorized", AuthoritiesConstants.USER);
        when(aclUtilService.canRead("WORKORDER", 42L)).thenReturn(false);
        when(aclUtilService.canWrite("WORKORDER", 42L)).thenReturn(false);

        assertThatThrownBy(() -> workOrderAclService.assertRead(42L)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> workOrderAclService.assertWrite(42L)).isInstanceOf(AccessDeniedException.class);

        authenticate("admin", AuthoritiesConstants.ADMIN);
        workOrderAclService.assertRead(42L);
        workOrderAclService.assertWrite(42L);
    }

    @Test
    void woArticlesShouldMaskPricesWithoutRoleCanSeePrice() {
        WoArticlesService woArticlesService = new WoArticlesService(woArticlesRepository, woArticlesMapper, workOrderAclService);
        WoArticles entity = new WoArticles();
        entity.setId(1L);
        entity.setWoId(42L);
        WoArticlesDTO dto = new WoArticlesDTO();
        dto.setId(1L);
        dto.setWoId(42L);
        dto.setPrixArticle(BigDecimal.TEN);
        dto.setPrixArticleHT(BigDecimal.ONE);

        when(aclUtilService.canRead("WORKORDER", 42L)).thenReturn(true);
        when(woArticlesRepository.findAllByWoId(42L)).thenReturn(List.of(entity));
        when(woArticlesMapper.toDto(entity)).thenReturn(dto);

        authenticate("reader", AuthoritiesConstants.USER);
        List<WoArticlesDTO> masked = woArticlesService.findByWoId(42L);
        assertThat(masked).hasSize(1);
        assertThat(masked.get(0).getPrixArticle()).isNull();
        assertThat(masked.get(0).getPrixArticleHT()).isNull();

        dto.setPrixArticle(BigDecimal.TEN);
        dto.setPrixArticleHT(BigDecimal.ONE);
        authenticate("pricer", AuthoritiesConstants.CAN_SEE_PRICE);
        List<WoArticlesDTO> visible = woArticlesService.findByWoId(42L);
        assertThat(visible.get(0).getPrixArticle()).isEqualByComparingTo("10");
        assertThat(visible.get(0).getPrixArticleHT()).isEqualByComparingTo("1");
    }
}
