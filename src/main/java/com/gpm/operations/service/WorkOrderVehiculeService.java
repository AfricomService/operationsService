package com.gpm.operations.service;

import com.gpm.operations.domain.WorkOrder;
import com.gpm.operations.domain.WorkOrderVehicule;
import com.gpm.operations.domain.enumeration.StatutWO;
import com.gpm.operations.repository.WorkOrderRepository;
import com.gpm.operations.repository.WorkOrderVehiculeRepository;
import com.gpm.operations.service.dto.VehiculeConflictDTO;
import com.gpm.operations.service.dto.WorkOrderVehiculeDTO;
import com.gpm.operations.service.mapper.WorkOrderVehiculeMapper;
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
 * Service Implementation for managing {@link WorkOrderVehicule}.
 */
@Service
@Transactional
public class WorkOrderVehiculeService {

    private static final String ENTITY_NAME = "operationsServiceWorkOrderVehicule";

    private final Logger log = LoggerFactory.getLogger(WorkOrderVehiculeService.class);

    private final WorkOrderVehiculeRepository workOrderVehiculeRepository;

    private final WorkOrderVehiculeMapper workOrderVehiculeMapper;

    private final WorkOrderRepository workOrderRepository;

    private final WorkOrderAclService workOrderAclService;

    public WorkOrderVehiculeService(
        WorkOrderVehiculeRepository workOrderVehiculeRepository,
        WorkOrderVehiculeMapper workOrderVehiculeMapper,
        WorkOrderRepository workOrderRepository,
        WorkOrderAclService workOrderAclService
    ) {
        this.workOrderVehiculeRepository = workOrderVehiculeRepository;
        this.workOrderVehiculeMapper = workOrderVehiculeMapper;
        this.workOrderRepository = workOrderRepository;
        this.workOrderAclService = workOrderAclService;
    }

    /**
     * Save a workOrderVehicule.
     *
     * @param workOrderVehiculeDTO the entity to save.
     * @return the persisted entity.
     */
    public WorkOrderVehiculeDTO save(WorkOrderVehiculeDTO workOrderVehiculeDTO) {
        log.debug("Request to save WorkOrderVehicule : {}", workOrderVehiculeDTO);
        if (workOrderVehiculeDTO.getWorkOrderId() != null) {
            workOrderAclService.assertWrite(workOrderVehiculeDTO.getWorkOrderId());
        }
        WorkOrderVehicule workOrderVehicule = workOrderVehiculeMapper.toEntity(workOrderVehiculeDTO);
        workOrderVehicule = workOrderVehiculeRepository.save(workOrderVehicule);
        return workOrderVehiculeMapper.toDto(workOrderVehicule);
    }

    /**
     * Partially update a workOrderVehicule.
     *
     * @param workOrderVehiculeDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<WorkOrderVehiculeDTO> partialUpdate(WorkOrderVehiculeDTO workOrderVehiculeDTO) {
        log.debug("Request to partially update WorkOrderVehicule : {}", workOrderVehiculeDTO);

        return workOrderVehiculeRepository
            .findById(workOrderVehiculeDTO.getId())
            .map(existingWorkOrderVehicule -> {
                if (existingWorkOrderVehicule.getWorkOrderId() != null) {
                    workOrderAclService.assertWrite(existingWorkOrderVehicule.getWorkOrderId());
                }
                workOrderVehiculeMapper.partialUpdate(existingWorkOrderVehicule, workOrderVehiculeDTO);

                return existingWorkOrderVehicule;
            })
            .map(workOrderVehiculeRepository::save)
            .map(workOrderVehiculeMapper::toDto);
    }

    /**
     * Get all the workOrderVehicules.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<WorkOrderVehiculeDTO> findAll() {
        log.debug("Request to get all WorkOrderVehicules");
        return workOrderVehiculeRepository
            .findAll()
            .stream()
            .map(workOrderVehiculeMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one workOrderVehicule by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<WorkOrderVehiculeDTO> findOne(Long id) {
        log.debug("Request to get WorkOrderVehicule : {}", id);
        return workOrderVehiculeRepository.findById(id).map(workOrderVehiculeMapper::toDto);
    }

    /**
     * Get all the workOrderVehicules linked to a given work order.
     *
     * @param workOrderId the id of the work order.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<WorkOrderVehiculeDTO> findByWorkOrderId(Long workOrderId) {
        log.debug("Request to get WorkOrderVehicules by workOrder : {}", workOrderId);
        workOrderAclService.assertRead(workOrderId);
        return workOrderVehiculeRepository
            .findByWorkOrderId(workOrderId)
            .stream()
            .map(workOrderVehiculeMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Vérifie si les véhicules donnés sont déjà affectés à un autre WorkOrder dont la période prévue
     * CHEVAUCHE [debut, fin] : existant.debut < fin ET existant.fin > debut.
     * Les work orders Annule / Fin et le work order courant (excludeWorkOrderId) sont ignorés.
     *
     * @param vehiculeIds les ids des véhicules à vérifier.
     * @param excludeWorkOrderId le work order courant à exclure (mode édition), peut être null.
     * @param debut début prévu du work order courant.
     * @param fin fin prévue du work order courant.
     * @return la liste des conflits détectés (vide si tous disponibles ou si les dates sont inconnues).
     */
    @Transactional(readOnly = true)
    public List<VehiculeConflictDTO> findConflicts(
        List<Long> vehiculeIds,
        Long excludeWorkOrderId,
        ZonedDateTime debut,
        ZonedDateTime fin
    ) {
        log.debug("Request to check vehicule disponibilité : {}, exclude={}, {} -> {}", vehiculeIds, excludeWorkOrderId, debut, fin);

        if (vehiculeIds == null || vehiculeIds.isEmpty() || debut == null || fin == null) {
            return List.of();
        }

        List<WorkOrderVehicule> links = workOrderVehiculeRepository.findByVehiculeIdIn(vehiculeIds);

        if (links.isEmpty()) {
            return List.of();
        }

        List<Long> workOrderIds = links.stream().map(WorkOrderVehicule::getWorkOrderId).distinct().collect(Collectors.toList());

        Map<Long, WorkOrder> workOrdersById = workOrderRepository
            .findAllById(workOrderIds)
            .stream()
            .collect(Collectors.toMap(WorkOrder::getId, wo -> wo));

        List<VehiculeConflictDTO> conflicts = new LinkedList<>();

        for (WorkOrderVehicule link : links) {
            WorkOrder wo = workOrdersById.get(link.getWorkOrderId());

            if (wo == null || wo.getDateHeureDebutPrev() == null || wo.getDateHeureFinPrev() == null) {
                continue;
            }
            if (excludeWorkOrderId != null && excludeWorkOrderId.equals(wo.getId())) {
                continue;
            }
            // Un work order annulé ou terminé ne bloque plus personne
            if (wo.getStatut() == StatutWO.Annule || wo.getStatut() == StatutWO.Fin) {
                continue;
            }
            // Chevauchement de périodes (bornes qui se touchent = pas de conflit)
            if (wo.getDateHeureDebutPrev().isBefore(fin) && wo.getDateHeureFinPrev().isAfter(debut)) {
                conflicts.add(
                    new VehiculeConflictDTO(
                        link.getVehiculeId(),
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
     * Replace the full list of vehicules linked to a work order
     * (deletes the existing links, then re-creates them from the given vehicule ids).
     *
     * @param workOrderId the id of the work order.
     * @param vehiculeIds the ids of the selected vehicules.
     * @return the persisted entities.
     */
    public List<WorkOrderVehiculeDTO> replaceForWorkOrder(Long workOrderId, List<Long> vehiculeIds) {
        log.debug("Request to replace WorkOrderVehicules for workOrder : {}, {}", workOrderId, vehiculeIds);
        workOrderAclService.assertWrite(workOrderId);

        List<Long> safeIds = vehiculeIds != null
            ? vehiculeIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toCollection(LinkedList::new))
            : new LinkedList<>();

        // Verrou serveur : on revérifie le chevauchement avec les dates ENREGISTRÉES du work order
        WorkOrder currentWo = workOrderRepository
            .findById(workOrderId)
            .orElseThrow(() -> new BadRequestAlertException("Work order introuvable", ENTITY_NAME, "idnotfound"));
        List<VehiculeConflictDTO> conflicts = findConflicts(
            safeIds,
            workOrderId,
            currentWo.getDateHeureDebutPrev(),
            currentWo.getDateHeureFinPrev()
        );
        if (!conflicts.isEmpty()) {
            String message = conflicts
                .stream()
                .map(c ->
                    "Véhicule (id " + c.getVehiculeId() + ") déjà affecté au work order " +
                        (c.getIdentifiantUnique() != null ? c.getIdentifiantUnique() : c.getWorkOrderId()) +
                        " du " + c.getDateHeureDebutPrev() + " au " + c.getDateHeureFinPrev() + "."
                )
                .collect(Collectors.joining("\n"));
            throw new BadRequestAlertException(message, ENTITY_NAME, "vehiculeindisponible");
        }

        workOrderVehiculeRepository.deleteByWorkOrderId(workOrderId);

        List<WorkOrderVehicule> entities = safeIds
            .stream()
            .map(vehiculeId -> new WorkOrderVehicule().workOrderId(workOrderId).vehiculeId(vehiculeId))
            .collect(Collectors.toCollection(LinkedList::new));

        return workOrderVehiculeRepository
            .saveAll(entities)
            .stream()
            .map(workOrderVehiculeMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Delete the workOrderVehicule by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete WorkOrderVehicule : {}", id);
        workOrderVehiculeRepository
            .findById(id)
            .map(WorkOrderVehicule::getWorkOrderId)
            .ifPresent(workOrderAclService::assertWrite);
        workOrderVehiculeRepository.deleteById(id);
    }
}
