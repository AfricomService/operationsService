package com.gpm.operations.service;

import com.gpm.operations.domain.AclSid;
import com.gpm.operations.domain.WorkOrder;
import com.gpm.operations.domain.enumeration.StatutWO;
import com.gpm.operations.repository.WorkOrderPhaseOtRepository;
import com.gpm.operations.repository.WorkOrderRepository;
import com.gpm.operations.security.AuthoritiesConstants;
import com.gpm.operations.security.SecurityUtils;
import com.gpm.operations.service.dto.TechnicienConflictDTO;
import com.gpm.operations.service.dto.WorkOrderDTO;
import com.gpm.operations.service.mapper.WorkOrderMapper;
import com.gpm.operations.web.rest.errors.BadRequestAlertException;
import java.time.ZonedDateTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link WorkOrder}.
 */
@Service
@Transactional
public class WorkOrderService {

    private static final String OBJECT_TYPE = WorkOrderAclService.OBJECT_TYPE;

    private final Logger log = LoggerFactory.getLogger(WorkOrderService.class);

    private final WorkOrderRepository workOrderRepository;

    private final WorkOrderMapper workOrderMapper;

    private final AclUtilService aclUtilService;

    private final WorkOrderAclService workOrderAclService;

    private final WorkOrderPhaseOtRepository workOrderPhaseOtRepository;

    public WorkOrderService(
        WorkOrderRepository workOrderRepository,
        WorkOrderMapper workOrderMapper,
        AclUtilService aclUtilService,
        WorkOrderAclService workOrderAclService,
        WorkOrderPhaseOtRepository workOrderPhaseOtRepository
    ) {
        this.workOrderRepository = workOrderRepository;
        this.workOrderMapper = workOrderMapper;
        this.aclUtilService = aclUtilService;
        this.workOrderAclService = workOrderAclService;
        this.workOrderPhaseOtRepository = workOrderPhaseOtRepository;
    }

    /**
     * Save a workOrder.
     *
     * @param workOrderDTO the entity to save.
     * @return the persisted entity.
     */
    public WorkOrderDTO save(WorkOrderDTO workOrderDTO) {
        log.debug("Request to save WorkOrder : {}", workOrderDTO);
        boolean canCreate = SecurityUtils.hasCurrentUserAnyOfAuthorities(AuthoritiesConstants.ADMIN, AuthoritiesConstants.CAN_CREATE_WO);
        if (!canCreate) {
            throw new AccessDeniedException("Vous n'avez pas le rôle requis pour créer un Work Order");
        }
        String currentLogin = SecurityUtils.getCurrentUserLogin().orElseThrow(() -> new RuntimeException("Current user login not found"));

        // Un nouveau WorkOrder démarre toujours avec le statut "Creation",
        // quelle que soit la valeur envoyée par le client.
        workOrderDTO.setStatut(StatutWO.Creation);
        workOrderDTO.setCreatedBy(currentLogin);

        // Verrou serveur : le responsable ne doit pas déjà être responsable d'un WO qui chevauche
        assertResponsableDisponible(workOrderDTO, null);

        // Type mission calculé côté serveur à partir du responsable mission (valeur du client ignorée)
        workOrderDTO.setTypeMission(
            workOrderAclService.resolveTypeMission(workOrderDTO.getAffaireId(), workOrderDTO.getResponsableId(), null)
        );

        WorkOrder workOrder = workOrderMapper.toEntity(workOrderDTO);
        workOrder.setCreatedBy(currentLogin);
        workOrder = workOrderRepository.save(workOrder);

        workOrderAclService.applyAclForState(workOrder, StatutWO.Creation);

        return withPermissions(workOrderMapper.toDto(workOrder));
    }

    /**
     * Update a workOrder.
     *
     * @param workOrderDTO the entity to save.
     * @return the persisted entity.
     */
    public WorkOrderDTO update(WorkOrderDTO workOrderDTO) {
        log.debug("Request to update WorkOrder : {}", workOrderDTO);
        assertWrite(workOrderDTO.getId()); // << ACL

        // Le statut ne peut changer que via /work-orders/{id}/transition/{event}
        WorkOrder existing = workOrderRepository
            .findById(workOrderDTO.getId())
            .orElseThrow(() -> new IllegalArgumentException("WorkOrder not found: " + workOrderDTO.getId()));
        StatutWO currentStatut = existing.getStatut();
        Long previousOtExterneId = existing.getOtExterneId();
        workOrderDTO.setStatut(currentStatut);

        // Un WO annulé ou terminé ne réserve plus personne : pas de contrôle
        if (currentStatut != StatutWO.Annule && currentStatut != StatutWO.Fin) {
            assertResponsableDisponible(workOrderDTO, workOrderDTO.getId());
        }

        // Type mission recalculé à chaque enregistrement (responsable ou affaire ont pu changer)
        workOrderDTO.setTypeMission(
            workOrderAclService.resolveTypeMission(
                workOrderDTO.getAffaireId(),
                workOrderDTO.getResponsableId(),
                workOrderDTO.getTypeMission()
            )
        );

        WorkOrder workOrder = workOrderMapper.toEntity(workOrderDTO);
        workOrder = workOrderRepository.save(workOrder);
        if (!java.util.Objects.equals(previousOtExterneId, workOrder.getOtExterneId())) {
            workOrderPhaseOtRepository.deleteByWorkOrderId(workOrder.getId());
        }
        workOrderAclService.applyAclForState(workOrder, workOrder.getStatut());
        return withPermissions(workOrderMapper.toDto(workOrder));
    }

    /**
     * Partially update a workOrder.
     *
     * @param workOrderDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<WorkOrderDTO> partialUpdate(WorkOrderDTO workOrderDTO) {
        log.debug("Request to partially update WorkOrder : {}", workOrderDTO);
        assertWrite(workOrderDTO.getId()); // << ACL

        // Interdit de modifier le statut par PATCH (null = ignoré par le mapper)
        workOrderDTO.setStatut(null);

        return workOrderRepository
            .findById(workOrderDTO.getId())
            .map(existingWorkOrder -> {
                workOrderMapper.partialUpdate(existingWorkOrder, workOrderDTO);

                // Recalcul sur l'état fusionné : toute valeur typeMission envoyée par le client est écrasée
                existingWorkOrder.setTypeMission(
                    workOrderAclService.resolveTypeMission(
                        existingWorkOrder.getAffaireId(),
                        existingWorkOrder.getResponsableId(),
                        existingWorkOrder.getTypeMission()
                    )
                );

                // Même verrou que update : on contrôle l'état résultant (après fusion des champs)
                if (existingWorkOrder.getStatut() != StatutWO.Annule && existingWorkOrder.getStatut() != StatutWO.Fin) {
                    WorkOrderDTO merged = workOrderMapper.toDto(existingWorkOrder);
                    assertResponsableDisponible(merged, existingWorkOrder.getId());
                }

                return existingWorkOrder;
            })
            .map(workOrderRepository::save)
            .map(saved -> {
                workOrderAclService.applyAclForState(saved, saved.getStatut());
                return saved;
            })
            .map(workOrderMapper::toDto)
            .map(this::withPermissions);
    }

    /**
     * Get all the workOrders (ACL filtered).
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<WorkOrderDTO> findAll(Pageable pageable) {
        log.debug("Request to get all WorkOrders");

        // << ACL : bypass admin
        if (SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN)) {
            return withPermissionsBatch(workOrderRepository.findAll(pageable).map(workOrderMapper::toDto));
        }

        List<Long> sidIds = currentSidIds();
        if (sidIds.isEmpty()) {
            return Page.empty(pageable);
        }
        return withPermissionsBatch(workOrderRepository.findAllAccessible(sidIds, pageable).map(workOrderMapper::toDto));
    }

    /**
     * Get all the workOrders, optionnellement filtrés par statut, client et recherche texte.
     * Seuls les WorkOrders accessibles à l'utilisateur courant sont retournés (sauf ADMIN).
     *
     * @param pageable   the pagination information.
     * @param statut     le statut à filtrer ; si {@code null}, ce filtre est ignoré.
     * @param clientId   le client à filtrer ; si {@code null}, ce filtre est ignoré.
     * @param search     texte recherché dans l'identifiant unique ; vide/null = ignoré.
     * @param affaireIds ids d'affaires (résolus côté projectservice) à inclure dans la recherche.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<WorkOrderDTO> findAllByStatut(
        Pageable pageable,
        StatutWO statut,
        Long clientId,
        String search,
        List<Long> affaireIds
    ) {
        log.debug("Request to get all WorkOrders with statut : {}, clientId : {}, search : {}", statut, clientId, search);
        String term = search == null ? "" : search.trim();
        List<Long> ids = (affaireIds == null || affaireIds.isEmpty()) ? List.of(-1L) : affaireIds;

        // << ACL : bypass admin
        if (SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN)) {
            return withPermissionsBatch(
                workOrderRepository.findAllWithFilters(statut, clientId, term, ids, pageable).map(workOrderMapper::toDto)
            );
        }

        // << ACL : seulement les work orders accessibles (filtrage en base, pagination préservée)
        List<Long> sidIds = currentSidIds();
        if (sidIds.isEmpty()) {
            return Page.empty(pageable);
        }
        return withPermissionsBatch(
            workOrderRepository
                .findAllWithFiltersAccessible(statut, clientId, term, ids, sidIds, pageable)
                .map(workOrderMapper::toDto)
        );
    }

    /**
     * Get one workOrder by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<WorkOrderDTO> findOne(Long id) {
        log.debug("Request to get WorkOrder : {}", id);
        return workOrderRepository
            .findById(id)
            .map(wo -> {
                boolean[] perms = workOrderAclService.resolvePermissions(wo.getId());
                if (!perms[0]) {
                    throw new AccessDeniedException("Pas d'accès en lecture au work order " + wo.getId());
                }
                WorkOrderDTO dto = workOrderMapper.toDto(wo);
                dto.setCanRead(perms[0]);
                dto.setCanWrite(perms[1]);
                return dto;
            });
    }

    /**
     * Delete the workOrder by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete WorkOrder : {}", id);
        assertWrite(id); // << ACL
        workOrderPhaseOtRepository.deleteByWorkOrderId(id);
        workOrderRepository.deleteById(id);
        aclUtilService.deleteAcl(OBJECT_TYPE, id);
    }

    /**
     * Must be called before a status transition: ADMIN, or WRITE access on the work order,
     * or ROLE_CAN_ACTIVATE_WO when reactivating from Fin.
     *
     * @param id the id of the workOrder.
     */
    @Transactional(readOnly = true)
    public void assertCanChangeStatut(Long id) {
        workOrderAclService.assertWrite(id);
    }

    /**
     * Le responsable est-il déjà responsable mission d'un autre WorkOrder dont la période prévue
     * CHEVAUCHE [debut, fin] ? existant.debut < fin ET existant.fin > debut.
     * Ignore le WO courant, ainsi que les WO Annule et Fin.
     */
    @Transactional(readOnly = true)
    public List<TechnicienConflictDTO> findResponsableConflicts(
        Long responsableId,
        Long excludeWorkOrderId,
        ZonedDateTime debut,
        ZonedDateTime fin
    ) {
        log.debug("Request to check responsable disponibilité : {}, exclude={}, {} -> {}", responsableId, excludeWorkOrderId, debut, fin);

        if (responsableId == null || debut == null || fin == null) {
            return List.of();
        }

        List<TechnicienConflictDTO> conflicts = new LinkedList<>();

        for (WorkOrder wo : workOrderRepository.findByResponsableId(responsableId)) {
            if (wo.getDateHeureDebutPrev() == null || wo.getDateHeureFinPrev() == null) {
                continue;
            }
            if (excludeWorkOrderId != null && excludeWorkOrderId.equals(wo.getId())) {
                continue;
            }
            if (wo.getStatut() == StatutWO.Annule || wo.getStatut() == StatutWO.Fin) {
                continue;
            }
            if (wo.getDateHeureDebutPrev().isBefore(fin) && wo.getDateHeureFinPrev().isAfter(debut)) {
                conflicts.add(
                    new TechnicienConflictDTO(
                        responsableId,
                        wo.getId(),
                        wo.getNumFicheIntervention(),
                        wo.getIdentifiantUnique(),
                        wo.getDateHeureDebutPrev(),
                        wo.getDateHeureFinPrev()
                    )
                );
            }
        }

        return conflicts;
    }

    private void assertResponsableDisponible(WorkOrderDTO dto, Long excludeWorkOrderId) {
        if (dto.getResponsableId() == null) {
            return;
        }
        List<TechnicienConflictDTO> conflicts = findResponsableConflicts(
            dto.getResponsableId(),
            excludeWorkOrderId,
            dto.getDateHeureDebutPrev(),
            dto.getDateHeureFinPrev()
        );
        if (!conflicts.isEmpty()) {
            TechnicienConflictDTO c = conflicts.get(0);
            throw new BadRequestAlertException(
                "Ce responsable est déjà responsable mission du work order " +
                    (c.getIdentifiantUnique() != null ? c.getIdentifiantUnique() : c.getWorkOrderId()) +
                    " du " + c.getDateHeureDebutPrev() + " au " + c.getDateHeureFinPrev() + ".",
                "operationsServiceWorkOrder",
                "responsableindisponible"
            );
        }
    }

    private WorkOrderDTO withPermissions(WorkOrderDTO dto) {
        dto.setCanRead(workOrderAclService.canRead(dto.getId()));
        dto.setCanWrite(workOrderAclService.canWrite(dto.getId()));
        return dto;
    }

    private Page<WorkOrderDTO> withPermissionsBatch(Page<WorkOrderDTO> page) {
        List<Long> ids = page.getContent().stream().map(WorkOrderDTO::getId).collect(Collectors.toList());
        if (ids.isEmpty()) {
            return page;
        }
        Map<Long, boolean[]> permsMap = workOrderAclService.resolvePermissionsBatch(ids);
        page.getContent().forEach(dto -> {
            boolean[] perms = permsMap.getOrDefault(dto.getId(), new boolean[] { false, false });
            dto.setCanRead(perms[0]);
            dto.setCanWrite(perms[1]);
        });
        return page;
    }

    private void assertWrite(Long id) {
        workOrderAclService.assertWrite(id);
    }

    private List<Long> currentSidIds() {
        return aclUtilService.getCurrentUserSids().stream().map(AclSid::getId).collect(Collectors.toList());
    }
}
