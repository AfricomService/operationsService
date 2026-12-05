package com.gpm.operations.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gpm.operations.IntegrationTest;
import com.gpm.operations.client.FinanceRestClient;
import com.gpm.operations.client.UserContactRestClient;
import com.gpm.operations.domain.WorkOrder;
import com.gpm.operations.domain.enumeration.StatutWO;
import com.gpm.operations.repository.WorkOrderRepository;
import com.gpm.operations.security.AuthoritiesConstants;
import com.gpm.operations.service.dto.AffaireAclInfoDTO;
import com.gpm.operations.service.dto.AutreResponsableDTO;
import com.gpm.operations.service.dto.WorkOrderDTO;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.UserRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

/**
 * End-to-end ACL and workflow integration tests for {@link WorkOrderResource}.
 */
@IntegrationTest
@AutoConfigureMockMvc
class WorkOrderAclIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WorkOrderRepository workOrderRepository;

    @MockBean
    private UserContactRestClient userContactRestClient;

    @MockBean
    private FinanceRestClient financeRestClient;

    @BeforeEach
    void setupRemoteMocks() {
        AffaireAclInfoDTO info = new AffaireAclInfoDTO();
        info.setSocieteId(10L);
        info.setClientId(20L);
        info.setResponsableProjetUserLogin("RespProjet");
        when(userContactRestClient.getAffaireAclInfo(1L)).thenReturn(info);
        when(userContactRestClient.getSocieteId(1L)).thenReturn(10L);

        when(userContactRestClient.getMatriculeByContactSocieteId(101L)).thenReturn("RespMission");
        when(userContactRestClient.getMatriculeByContactSocieteId(102L)).thenReturn("ValideurUser");
        when(userContactRestClient.getMatriculeByContactSocieteId(103L)).thenReturn("CoordUser");

        when(userContactRestClient.getMatriculesToGrantPermission("MANAGER", 10L)).thenReturn(List.of("ManagerUser"));
        when(userContactRestClient.getMatriculesToGrantPermission("LOGISTIQUE", 10L)).thenReturn(List.of("LogistiqueUser"));
        when(userContactRestClient.getMatriculesToGrantPermission("TECHNIQUE", 10L)).thenReturn(List.of("TechCompanyUser"));
        when(userContactRestClient.getMatriculesToGrantPermission("ACHAT", 10L)).thenReturn(List.of("AchatUser"));

        AutreResponsableDTO otResp = new AutreResponsableDTO();
        otResp.setContactSocieteId(201L);
        when(financeRestClient.getOtExterneAutresResponsables(1L)).thenReturn(List.of(otResp));
        when(financeRestClient.getBonCommandeAutresResponsables(1L)).thenReturn(Collections.emptyList());
        when(userContactRestClient.getMatriculesByContactSocieteIds(anyList())).thenReturn(List.of("AutreRespUser"));
        when(userContactRestClient.getClientContactLogins(20L)).thenReturn(List.of("c-0001-26-002"));
    }

    private WorkOrderDTO buildSampleWorkOrderDTO() {
        WorkOrderDTO dto = new WorkOrderDTO();
        dto.setClientId(20L);
        dto.setAffaireId(1L);
        dto.setOtExterneId(1L);
        dto.setBonCommandeId(1L);
        dto.setResponsableId(101L);
        dto.setValideur(102L);
        dto.setCoordinateur(103L);
        dto.setDateHeureDebutPrev(ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC));
        dto.setDateHeureFinPrev(ZonedDateTime.ofInstant(Instant.ofEpochMilli(3600000L), ZoneOffset.UTC));
        dto.setMissionDeNuit(false);
        dto.setHebergement(false);
        dto.setStatut(StatutWO.Creation);
        return dto;
    }

    private static UserRequestPostProcessor asUser(String login, String... roles) {
        SimpleGrantedAuthority[] authorities = Arrays.stream(roles)
            .map(SimpleGrantedAuthority::new)
            .toArray(SimpleGrantedAuthority[]::new);
        return user(login).authorities(authorities);
    }

    private Long createWorkOrderAs(String login, String... roles) throws Exception {
        MvcResult res = mockMvc
            .perform(
                post("/api/work-orders")
                    .with(csrf())
                    .with(asUser(login, roles))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(buildSampleWorkOrderDTO()))
            )
            .andExpect(status().isCreated())
            .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        return json.get("id").asLong();
    }

    @Test
    @Transactional
    void createShouldRequireRoleCanCreateWo() throws Exception {
        mockMvc
            .perform(
                post("/api/work-orders")
                    .with(csrf())
                    .with(asUser("creator", AuthoritiesConstants.USER))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestUtil.convertObjectToJsonBytes(buildSampleWorkOrderDTO()))
            )
            .andExpect(status().isForbidden());

        Long createdId = createWorkOrderAs("creator", AuthoritiesConstants.CAN_CREATE_WO);
        assertThat(createdId).isNotNull();
    }

    @Test
    @Transactional
    void fullWorkflowAndAclMatrixShouldAdvanceWithoutWoRoles() throws Exception {
        Long woId = createWorkOrderAs("creator", AuthoritiesConstants.CAN_CREATE_WO);

        // Unauthorized user cannot read or transition
        mockMvc
            .perform(get("/api/work-orders/{id}", woId).with(asUser("stranger", AuthoritiesConstants.USER)))
            .andExpect(status().isForbidden());

        // Manager & AutreResponsable have READ only in Creation (canRead=true, canWrite=false)
        mockMvc
            .perform(get("/api/work-orders/{id}", woId).with(asUser("ManagerUser", AuthoritiesConstants.USER)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canRead").value(true))
            .andExpect(jsonPath("$.canWrite").value(false));

        mockMvc
            .perform(get("/api/work-orders/{id}", woId).with(asUser("AutreRespUser", AuthoritiesConstants.USER)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canRead").value(true))
            .andExpect(jsonPath("$.canWrite").value(false));

        // Manager cannot trigger START_EXECUTION (READ only)
        mockMvc
            .perform(
                post("/api/work-orders/{id}/transition/{event}", woId, "START_EXECUTION")
                    .with(csrf())
                    .with(asUser("ManagerUser", AuthoritiesConstants.USER))
            )
            .andExpect(status().isForbidden());

        // 1. Creation -> ExecutionTravaux (triggered by JobCreator WITHOUT ROLE_WO_EXECUTE)
        mockMvc
            .perform(
                post("/api/work-orders/{id}/transition/{event}", woId, "START_EXECUTION")
                    .with(csrf())
                    .with(asUser("creator", AuthoritiesConstants.USER))
            )
            .andExpect(status().isOk())
            .andExpect(content().string("\"ExecutionTravaux\""));

        // Client contact now has READ access
        mockMvc
            .perform(get("/api/work-orders/{id}", woId).with(asUser("c-0001-26-002", AuthoritiesConstants.USER)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canRead").value(true))
            .andExpect(jsonPath("$.canWrite").value(false));

        // 2. ExecutionTravaux -> VerificationWO (triggered by ResponsableMission WITHOUT ROLE_WO_VERIFY)
        mockMvc
            .perform(
                post("/api/work-orders/{id}/transition/{event}", woId, "VERIFY")
                    .with(csrf())
                    .with(asUser("RespMission", AuthoritiesConstants.USER))
            )
            .andExpect(status().isOk())
            .andExpect(content().string("\"VerificationWO\""));

        // JobCreator lost WRITE on VerificationWO and retained READ
        mockMvc
            .perform(get("/api/work-orders/{id}", woId).with(asUser("creator", AuthoritiesConstants.USER)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canRead").value(true))
            .andExpect(jsonPath("$.canWrite").value(false));

        // 3. VerificationWO -> ValidationTechnique (Valideur)
        mockMvc
            .perform(
                post("/api/work-orders/{id}/transition/{event}", woId, "VALIDATE_TECH")
                    .with(csrf())
                    .with(asUser("ValideurUser", AuthoritiesConstants.USER))
            )
            .andExpect(status().isOk())
            .andExpect(content().string("\"ValidationTechnique\""));

        // 4. ValidationTechnique -> ValidationRessources (Coordinateur)
        mockMvc
            .perform(
                post("/api/work-orders/{id}/transition/{event}", woId, "VALIDATE_RESOURCES")
                    .with(csrf())
                    .with(asUser("CoordUser", AuthoritiesConstants.USER))
            )
            .andExpect(status().isOk())
            .andExpect(content().string("\"ValidationRessources\""));

        // 5. ValidationRessources -> Facturation (Logistique)
        mockMvc
            .perform(
                post("/api/work-orders/{id}/transition/{event}", woId, "TO_FACTURATION")
                    .with(csrf())
                    .with(asUser("LogistiqueUser", AuthoritiesConstants.USER))
            )
            .andExpect(status().isOk())
            .andExpect(content().string("\"Facturation\""));

        // 6. Facturation -> Fin (Achat)
        mockMvc
            .perform(
                post("/api/work-orders/{id}/transition/{event}", woId, "FINISH")
                    .with(csrf())
                    .with(asUser("AchatUser", AuthoritiesConstants.USER))
            )
            .andExpect(status().isOk())
            .andExpect(content().string("\"Fin\""));

        // Fin is READ only even for AchatUser; only ROLE_CAN_ACTIVATE_WO or ADMIN can REACTIVATE
        mockMvc
            .perform(get("/api/work-orders/{id}", woId).with(asUser("AchatUser", AuthoritiesConstants.USER)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canRead").value(true))
            .andExpect(jsonPath("$.canWrite").value(false));

        mockMvc
            .perform(
                post("/api/work-orders/{id}/transition/{event}", woId, "REACTIVATE")
                    .with(csrf())
                    .with(asUser("AchatUser", AuthoritiesConstants.USER))
            )
            .andExpect(status().isForbidden());

        mockMvc
            .perform(
                post("/api/work-orders/{id}/transition/{event}", woId, "REACTIVATE")
                    .with(csrf())
                    .with(asUser("activator", AuthoritiesConstants.CAN_ACTIVATE_WO))
            )
            .andExpect(status().isOk())
            .andExpect(content().string("\"ExecutionTravaux\""));

        WorkOrder reloaded = workOrderRepository.findById(woId).orElseThrow();
        assertThat(reloaded.getStatut()).isEqualTo(StatutWO.ExecutionTravaux);
    }

    @Test
    @Transactional
    void cancelTransitionShouldLockWorkOrderReadOnly() throws Exception {
        Long woId = createWorkOrderAs("creator", AuthoritiesConstants.CAN_CREATE_WO);

        mockMvc
            .perform(
                post("/api/work-orders/{id}/transition/{event}", woId, "CANCEL")
                    .with(csrf())
                    .with(asUser("RespProjet", AuthoritiesConstants.USER))
            )
            .andExpect(status().isOk())
            .andExpect(content().string("\"Annule\""));

        mockMvc
            .perform(get("/api/work-orders/{id}", woId).with(asUser("creator", AuthoritiesConstants.USER)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.canRead").value(true))
            .andExpect(jsonPath("$.canWrite").value(false));
    }
}
