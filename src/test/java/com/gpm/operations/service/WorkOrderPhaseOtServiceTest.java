package com.gpm.operations.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.gpm.operations.client.FinanceRestClient;
import com.gpm.operations.domain.WorkOrder;
import com.gpm.operations.domain.WorkOrderPhaseOt;
import com.gpm.operations.domain.enumeration.StatutWO;
import com.gpm.operations.repository.WorkOrderPhaseOtRepository;
import com.gpm.operations.repository.WorkOrderRepository;
import com.gpm.operations.service.dto.OtExternePhaseHistoryDTO;
import com.gpm.operations.service.dto.WorkOrderPhaseOtDTO;
import com.gpm.operations.service.mapper.WorkOrderPhaseOtMapper;
import com.gpm.operations.web.rest.errors.BadRequestAlertException;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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
class WorkOrderPhaseOtServiceTest {

    private static final Set<StatutWO> NON_LOCKING_STATUTS = EnumSet.of(StatutWO.Creation, StatutWO.Annule);

    @Mock
    private WorkOrderPhaseOtRepository workOrderPhaseOtRepository;

    @Mock
    private WorkOrderPhaseOtMapper workOrderPhaseOtMapper;

    @Mock
    private WorkOrderRepository workOrderRepository;

    @Mock
    private WorkOrderAclService workOrderAclService;

    @Mock
    private FinanceRestClient financeRestClient;

    private WorkOrderPhaseOtService service;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        service = new WorkOrderPhaseOtService(
            workOrderPhaseOtRepository,
            workOrderPhaseOtMapper,
            workOrderRepository,
            workOrderAclService,
            financeRestClient
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void findUsedPhaseOtIdsShouldDelegateWithExcludeFallback() {
        when(workOrderPhaseOtRepository.findUsedPhaseOtIds(10L, NON_LOCKING_STATUTS, -1L)).thenReturn(List.of(100L, 101L));

        List<Long> result = service.findUsedPhaseOtIds(10L, null);

        assertThat(result).containsExactly(100L, 101L);
        verify(workOrderPhaseOtRepository).findUsedPhaseOtIds(10L, NON_LOCKING_STATUTS, -1L);
    }

    @Test
    void replaceForWorkOrderShouldSaveDistinctPhasesAndPreserveReplanifieeFlagAndDates() {
        ZonedDateTime existingAffDate = ZonedDateTime.now().minusDays(2);
        ZonedDateTime existingReplanDate = ZonedDateTime.now().minusDays(1);
        WorkOrder wo = new WorkOrder().id(1L).otExterneId(20L);
        when(workOrderRepository.findById(1L)).thenReturn(Optional.of(wo));
        when(workOrderPhaseOtRepository.findByWorkOrderId(1L))
            .thenReturn(
                List.of(
                    new WorkOrderPhaseOt()
                        .id(9L)
                        .workOrderId(1L)
                        .otExterneId(20L)
                        .phaseOtId(5L)
                        .replanifiee(true)
                        .dateAffectation(existingAffDate)
                        .dateReplanification(existingReplanDate)
                )
            );
        when(workOrderPhaseOtRepository.findLockedPhaseConflicts(20L, List.of(6L), NON_LOCKING_STATUTS, 1L))
            .thenReturn(Collections.emptyList());
        when(workOrderPhaseOtRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        when(workOrderPhaseOtMapper.toDto(any(WorkOrderPhaseOt.class))).thenAnswer(invocation -> {
            WorkOrderPhaseOt e = invocation.getArgument(0);
            WorkOrderPhaseOtDTO dto = new WorkOrderPhaseOtDTO();
            dto.setWorkOrderId(e.getWorkOrderId());
            dto.setOtExterneId(e.getOtExterneId());
            dto.setPhaseOtId(e.getPhaseOtId());
            dto.setReplanifiee(e.getReplanifiee());
            dto.setDateAffectation(e.getDateAffectation());
            dto.setDateReplanification(e.getDateReplanification());
            return dto;
        });

        List<WorkOrderPhaseOtDTO> saved = service.replaceForWorkOrder(1L, 20L, List.of(5L, 6L, 5L));

        assertThat(saved).hasSize(2);
        assertThat(saved).extracting(WorkOrderPhaseOtDTO::getPhaseOtId).containsExactly(5L, 6L);
        assertThat(saved).extracting(WorkOrderPhaseOtDTO::getReplanifiee).containsExactly(true, false);
        assertThat(saved.get(0).getDateAffectation()).isEqualTo(existingAffDate);
        assertThat(saved.get(0).getDateReplanification()).isEqualTo(existingReplanDate);
        assertThat(saved.get(1).getDateAffectation()).isNotNull();
        assertThat(saved.get(1).getDateReplanification()).isNull();
        verify(workOrderAclService).assertWrite(1L);
        verify(workOrderPhaseOtRepository).deleteByWorkOrderId(1L);
    }

    @Test
    void replaceForWorkOrderShouldThrowWhenPhaseLockedByAnotherActiveWorkOrder() {
        WorkOrder wo = new WorkOrder().id(1L).otExterneId(20L);
        when(workOrderRepository.findById(1L)).thenReturn(Optional.of(wo));
        when(workOrderPhaseOtRepository.findByWorkOrderId(1L)).thenReturn(Collections.emptyList());
        when(workOrderPhaseOtRepository.findLockedPhaseConflicts(20L, List.of(5L), NON_LOCKING_STATUTS, 1L))
            .thenReturn(Collections.singletonList(new Object[] { 5L, 99L, "WO-0099-26" }));

        assertThatThrownBy(() -> service.replaceForWorkOrder(1L, 20L, List.of(5L)))
            .isInstanceOf(BadRequestAlertException.class)
            .hasMessageContaining("WO-0099-26");
        verify(workOrderPhaseOtRepository, never()).saveAll(anyList());
    }

    @Test
    void assertWorkOrderPhasesAvailableForActivationShouldIgnoreReplanifiedAndThrowOnActiveConflict() {
        WorkOrder wo = new WorkOrder().id(1L).otExterneId(20L);
        when(workOrderPhaseOtRepository.findByWorkOrderId(1L))
            .thenReturn(
                List.of(
                    new WorkOrderPhaseOt().workOrderId(1L).otExterneId(20L).phaseOtId(6L).replanifiee(true),
                    new WorkOrderPhaseOt().workOrderId(1L).otExterneId(20L).phaseOtId(7L).replanifiee(false)
                )
            );
        when(workOrderPhaseOtRepository.findLockedPhaseConflicts(20L, List.of(7L), NON_LOCKING_STATUTS, 1L))
            .thenReturn(Collections.singletonList(new Object[] { 7L, 88L, "WO-0088-26" }));

        assertThatThrownBy(() -> service.assertWorkOrderPhasesAvailableForActivation(wo))
            .isInstanceOf(BadRequestAlertException.class)
            .hasMessageContaining("WO-0088-26");
    }

    @Test
    void replanifierPhaseShouldMarkActiveLinksAsReplanifieeWhenOtWritable() {
        when(financeRestClient.canWriteOtExterne(20L)).thenReturn(true);
        WorkOrderPhaseOt link = new WorkOrderPhaseOt().id(15L).workOrderId(1L).otExterneId(20L).phaseOtId(7L).replanifiee(false);
        when(workOrderPhaseOtRepository.findActiveLinksToReplan(20L, 7L, NON_LOCKING_STATUTS)).thenReturn(List.of(link));

        service.replanifierPhase(20L, 7L);

        assertThat(link.getReplanifiee()).isTrue();
        assertThat(link.getDateReplanification()).isNotNull();
        verify(workOrderPhaseOtRepository).saveAll(List.of(link));
    }

    @Test
    void replanifierPhaseShouldAllowAdminWithoutFeignCall() {
        SecurityContextHolder
            .getContext()
            .setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "n/a", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))
            );
        WorkOrderPhaseOt link = new WorkOrderPhaseOt().id(15L).workOrderId(1L).otExterneId(20L).phaseOtId(7L).replanifiee(false);
        when(workOrderPhaseOtRepository.findActiveLinksToReplan(20L, 7L, NON_LOCKING_STATUTS)).thenReturn(List.of(link));

        service.replanifierPhase(20L, 7L);

        assertThat(link.getReplanifiee()).isTrue();
        verifyNoInteractions(financeRestClient);
    }

    @Test
    void replanifierPhaseShouldDenyWhenUserCannotWriteOtExterne() {
        when(financeRestClient.canWriteOtExterne(20L)).thenReturn(false);

        assertThatThrownBy(() -> service.replanifierPhase(20L, 7L)).isInstanceOf(AccessDeniedException.class);
        verify(workOrderPhaseOtRepository, never()).saveAll(anyList());
    }

    @Test
    void replanifierPhaseShouldThrowBadRequestWhenNoActiveLockExists() {
        when(financeRestClient.canWriteOtExterne(20L)).thenReturn(true);
        when(workOrderPhaseOtRepository.findActiveLinksToReplan(20L, 7L, NON_LOCKING_STATUTS)).thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> service.replanifierPhase(20L, 7L))
            .isInstanceOf(BadRequestAlertException.class)
            .hasMessageContaining("verrouillée");
    }

    @Test
    void markAffectationDatesOnActivationShouldUpdateNonReplanifiedLinksOnly() {
        WorkOrderPhaseOt replanified = new WorkOrderPhaseOt()
            .id(1L)
            .workOrderId(50L)
            .otExterneId(20L)
            .phaseOtId(5L)
            .replanifiee(true)
            .dateAffectation(null);
        WorkOrderPhaseOt active = new WorkOrderPhaseOt()
            .id(2L)
            .workOrderId(50L)
            .otExterneId(20L)
            .phaseOtId(6L)
            .replanifiee(false)
            .dateAffectation(null);
        when(workOrderPhaseOtRepository.findByWorkOrderId(50L)).thenReturn(List.of(replanified, active));

        service.markAffectationDatesOnActivation(50L);

        assertThat(replanified.getDateAffectation()).isNull();
        assertThat(active.getDateAffectation()).isNotNull();
        verify(workOrderPhaseOtRepository).saveAll(List.of(active));
    }

    @Test
    void findPhaseHistoryByOtExterneShouldDelegateToRepository() {
        OtExternePhaseHistoryDTO row = new OtExternePhaseHistoryDTO(
            1L,
            5L,
            100L,
            "WO-0100-26",
            StatutWO.ExecutionTravaux,
            false,
            ZonedDateTime.now(),
            null
        );
        when(workOrderPhaseOtRepository.findPhaseHistoryByOtExterneId(20L, StatutWO.Creation, StatutWO.Annule))
            .thenReturn(List.of(row));

        List<OtExternePhaseHistoryDTO> result = service.findPhaseHistoryByOtExterne(20L);

        assertThat(result).containsExactly(row);
    }
}
