package com.gpm.operations.service;

import com.gpm.operations.domain.WorkOrder;
import com.gpm.operations.domain.WorkOrderRessource;
import com.gpm.operations.domain.enumeration.StatutWO;
import com.gpm.operations.repository.WorkOrderRepository;
import com.gpm.operations.repository.WorkOrderRessourceRepository;
import com.gpm.operations.service.dto.RessourceConflictDTO;
import com.gpm.operations.service.dto.WorkOrderRessourceDTO;
import com.gpm.operations.service.mapper.WorkOrderRessourceMapper;
import com.gpm.operations.web.rest.errors.BadRequestAlertException;
import java.time.ZonedDateTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link WorkOrderRessource}.
 */
@Service
@Transactional
public class WorkOrderRessourceService {

    private static final String ENTITY_NAME = "operationsServiceWorkOrderRessource";

    private final Logger log = LoggerFactory.getLogger(WorkOrderRessourceService.class);

    private final WorkOrderRessourceRepository workOrderRessourceRepository;

    private final WorkOrderRessourceMapper workOrderRessourceMapper;

    private final WorkOrderRepository workOrderRepository;

    private final WorkOrderAclService workOrderAclService;

    public WorkOrderRessourceService(
        WorkOrderRessourceRepository workOrderRessourceRepository,
        WorkOrderRessourceMapper workOrderRessourceMapper,
        WorkOrderRepository workOrderRepository,
        WorkOrderAclService workOrderAclService
    ) {
        this.workOrderRessourceRepository = workOrderRessourceRepository;
        this.workOrderRessourceMapper = workOrderRessourceMapper;
        this.workOrderRepository = workOrderRepository;
        this.workOrderAclService = workOrderAclService;
    }

    /**
     * Save a workOrderRessource.
     *
     * @param workOrderRessourceDTO the entity to save.
     * @return the persisted entity.
     */
    public WorkOrderRessourceDTO save(WorkOrderRessourceDTO workOrderRessourceDTO) {
        log.debug("Request to save WorkOrderRessource : {}", workOrderRessourceDTO);
        if (workOrderRessourceDTO.getWorkOrderId() != null) {
            workOrderAclService.assertWrite(workOrderRessourceDTO.getWorkOrderId());
        }
        WorkOrderRessource workOrderRessource = workOrderRessourceMapper.toEntity(workOrderRessourceDTO);
        workOrderRessource = workOrderRessourceRepository.save(workOrderRessource);
        return workOrderRessourceMapper.toDto(workOrderRessource);
    }

    /**
     * Partially update a workOrderRessource.
     *
     * @param workOrderRessourceDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<WorkOrderRessourceDTO> partialUpdate(WorkOrderRessourceDTO workOrderRessourceDTO) {
        log.debug("Request to partially update WorkOrderRessource : {}", workOrderRessourceDTO);

        return workOrderRessourceRepository
            .findById(workOrderRessourceDTO.getId())
            .map(existingWorkOrderRessource -> {
                if (existingWorkOrderRessource.getWorkOrderId() != null) {
                    workOrderAclService.assertWrite(existingWorkOrderRessource.getWorkOrderId());
                }
                workOrderRessourceMapper.partialUpdate(existingWorkOrderRessource, workOrderRessourceDTO);

                return existingWorkOrderRessource;
            })
            .map(workOrderRessourceRepository::save)
            .map(workOrderRessourceMapper::toDto);
    }

    /**
     * Get all the workOrderRessources.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<WorkOrderRessourceDTO> findAll() {
        log.debug("Request to get all WorkOrderRessources");
        return workOrderRessourceRepository
            .findAll()
            .stream()
            .map(workOrderRessourceMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one workOrderRessource by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<WorkOrderRessourceDTO> findOne(Long id) {
        log.debug("Request to get WorkOrderRessource : {}", id);
        return workOrderRessourceRepository.findById(id).map(workOrderRessourceMapper::toDto);
    }

    /**
     * Get all the workOrderRessources linked to a given work order.
     *
     * @param workOrderId the id of the work order.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<WorkOrderRessourceDTO> findByWorkOrderId(Long workOrderId) {
        log.debug("Request to get WorkOrderRessources by workOrder : {}", workOrderId);
        workOrderAclService.assertRead(workOrderId);
        return workOrderRessourceRepository
            .findByWorkOrderId(workOrderId)
            .stream()
            .map(workOrderRessourceMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Vérifie si les ressources données sont déjà affectées à un autre WorkOrder dont la période prévue
     * CHEVAUCHE [debut, fin] : existant.debut < fin ET existant.fin > debut.
     * Les work orders Annule / Fin et le work order courant (excludeWorkOrderId) sont ignorés.
     *
     * @param ressourceIds les ids des ressources à vérifier.
     * @param excludeWorkOrderId le work order courant à exclure (mode édition), peut être null.
     * @param debut début prévu du work order courant.
     * @param fin fin prévue du work order courant.
     * @return la liste des conflits détectés (vide si toutes disponibles ou si les dates sont inconnues).
     */
    @Transactional(readOnly = true)
    public List<RessourceConflictDTO> findConflicts(
        List<Long> ressourceIds,
        Long excludeWorkOrderId,
        ZonedDateTime debut,
        ZonedDateTime fin
    ) {
        log.debug("Request to check ressource disponibilité : {}, exclude={}, {} -> {}", ressourceIds, excludeWorkOrderId, debut, fin);

        if (ressourceIds == null || ressourceIds.isEmpty() || debut == null || fin == null) {
            return List.of();
        }

        List<WorkOrderRessource> links = workOrderRessourceRepository.findByRessourceIdIn(ressourceIds);

        if (links.isEmpty()) {
            return List.of();
        }

        List<Long> workOrderIds = links.stream().map(WorkOrderRessource::getWorkOrderId).distinct().collect(Collectors.toList());

        Map<Long, WorkOrder> workOrdersById = workOrderRepository
            .findAllById(workOrderIds)
            .stream()
            .collect(Collectors.toMap(WorkOrder::getId, wo -> wo));

        List<RessourceConflictDTO> conflicts = new LinkedList<>();

        for (WorkOrderRessource link : links) {
            WorkOrder wo = workOrdersById.get(link.getWorkOrderId());

            if (wo == null || wo.getDateHeureDebutPrev() == null || wo.getDateHeureFinPrev() == null) {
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
                    new RessourceConflictDTO(
                        link.getRessourceId(),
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

    /**
     * Replace the full list of ressources linked to a work order
     * (deletes the existing links, then re-creates them from the given ressource ids).
     *
     * @param workOrderId the id of the work order.
     * @param ressourceIds the ids of the selected ressources.
     * @return the persisted entities.
     */
    public List<WorkOrderRessourceDTO> replaceForWorkOrder(Long workOrderId, List<Long> ressourceIds) {
        log.debug("Request to replace WorkOrderRessources for workOrder : {}, {}", workOrderId, ressourceIds);
        workOrderAclService.assertWrite(workOrderId);

        List<Long> safeIds = ressourceIds != null
            ? ressourceIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toCollection(LinkedList::new))
            : new LinkedList<>();

        // Verrou serveur : on revérifie le chevauchement avec les dates ENREGISTRÉES du work order
        WorkOrder currentWo = workOrderRepository
            .findById(workOrderId)
            .orElseThrow(() -> new BadRequestAlertException("Work order introuvable", ENTITY_NAME, "idnotfound"));
        List<RessourceConflictDTO> conflicts = findConflicts(
            safeIds,
            workOrderId,
            currentWo.getDateHeureDebutPrev(),
            currentWo.getDateHeureFinPrev()
        );
        if (!conflicts.isEmpty()) {
            String message = conflicts
                .stream()
                .map(c ->
                    "Ressource (id " + c.getRessourceId() + ") déjà affectée au work order " +
                        (c.getIdentifiantUnique() != null ? c.getIdentifiantUnique() : c.getWorkOrderId()) +
                        " du " + c.getDateHeureDebutPrev() + " au " + c.getDateHeureFinPrev() + "."
                )
                .collect(Collectors.joining("\n"));
            throw new BadRequestAlertException(message, ENTITY_NAME, "ressourceindisponible");
        }

        workOrderRessourceRepository.deleteByWorkOrderId(workOrderId);

        List<WorkOrderRessource> entities = safeIds
            .stream()
            .map(ressourceId -> new WorkOrderRessource().workOrderId(workOrderId).ressourceId(ressourceId))
            .collect(Collectors.toCollection(LinkedList::new));

        return workOrderRessourceRepository
            .saveAll(entities)
            .stream()
            .map(workOrderRessourceMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Delete the workOrderRessource by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete WorkOrderRessource : {}", id);
        workOrderRessourceRepository
            .findById(id)
            .map(WorkOrderRessource::getWorkOrderId)
            .ifPresent(workOrderAclService::assertWrite);
        workOrderRessourceRepository.deleteById(id);
    }
}
