package com.gpm.operations.service;

import com.gpm.operations.domain.DemandeEspece;
import com.gpm.operations.repository.DemandeEspeceRepository;
import com.gpm.operations.security.AuthoritiesConstants;
import com.gpm.operations.security.SecurityUtils;
import com.gpm.operations.service.dto.DemandeEspeceDTO;
import com.gpm.operations.service.mapper.DemandeEspeceMapper;
import com.gpm.operations.web.rest.errors.BadRequestAlertException;
import java.time.ZonedDateTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link DemandeEspece}.
 */
@Service
@Transactional
public class DemandeEspeceService {

    public static final String STATUT_EN_COURS = "ENCOURS";
    private static final String ROLE_CLIENT = "ROLE_CLIENT";
    private static final String ENTITY_NAME = "operationsServiceDemandeEspece";

    private final Logger log = LoggerFactory.getLogger(DemandeEspeceService.class);

    private final DemandeEspeceRepository demandeEspeceRepository;

    private final DemandeEspeceMapper demandeEspeceMapper;

    private final WorkOrderAclService workOrderAclService;

    public DemandeEspeceService(
        DemandeEspeceRepository demandeEspeceRepository,
        DemandeEspeceMapper demandeEspeceMapper,
        WorkOrderAclService workOrderAclService
    ) {
        this.demandeEspeceRepository = demandeEspeceRepository;
        this.demandeEspeceMapper = demandeEspeceMapper;
        this.workOrderAclService = workOrderAclService;
    }

    /**
     * Crée une demande espèce : statut, date et lien work order sont imposés par le serveur.
     */
    public DemandeEspeceDTO create(DemandeEspeceDTO demandeEspeceDTO) {
        log.debug("Request to create DemandeEspece : {}", demandeEspeceDTO);
        assertNotClient();
        workOrderAclService.assertWrite(demandeEspeceDTO.getWorkOrderId());

        demandeEspeceDTO.setId(null);
        demandeEspeceDTO.setStatut(STATUT_EN_COURS);
        demandeEspeceDTO.setDate(ZonedDateTime.now());

        DemandeEspece demandeEspece = demandeEspeceMapper.toEntity(demandeEspeceDTO);
        demandeEspece = demandeEspeceRepository.save(demandeEspece);
        return demandeEspeceMapper.toDto(demandeEspece);
    }

    /**
     * Met à jour montant, motif et bénéficiaire uniquement (statut, date et work order restent inchangés).
     */
    public DemandeEspeceDTO update(DemandeEspeceDTO demandeEspeceDTO) {
        log.debug("Request to update DemandeEspece : {}", demandeEspeceDTO);
        assertNotClient();
        DemandeEspece existing = demandeEspeceRepository
            .findById(demandeEspeceDTO.getId())
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));

        workOrderAclService.assertWrite(existing.getWorkOrderId());
        assertEnCours(existing);

        existing.setMontant(demandeEspeceDTO.getMontant());
        existing.setMotif(demandeEspeceDTO.getMotif());
        existing.setBeneficiaireId(demandeEspeceDTO.getBeneficiaireId());

        return demandeEspeceMapper.toDto(demandeEspeceRepository.save(existing));
    }

    public Optional<DemandeEspeceDTO> partialUpdate(DemandeEspeceDTO demandeEspeceDTO) {
        log.debug("Request to partially update DemandeEspece : {}", demandeEspeceDTO);
        assertNotClient();

        return demandeEspeceRepository
            .findById(demandeEspeceDTO.getId())
            .map(existing -> {
                workOrderAclService.assertWrite(existing.getWorkOrderId());
                assertEnCours(existing);

                // Champs gérés par le serveur : null = ignoré par le mapper
                demandeEspeceDTO.setWorkOrderId(null);
                demandeEspeceDTO.setStatut(null);
                demandeEspeceDTO.setDate(null);

                demandeEspeceMapper.partialUpdate(existing, demandeEspeceDTO);
                return existing;
            })
            .map(demandeEspeceRepository::save)
            .map(demandeEspeceMapper::toDto);
    }

    /**
     * Toutes les demandes : réservé à l'ADMIN (les autres passent par findByWorkOrder).
     */
    @Transactional(readOnly = true)
    public List<DemandeEspeceDTO> findAll() {
        log.debug("Request to get all DemandeEspeces");
        if (!SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN)) {
            throw new AccessDeniedException("Accès réservé à l'administrateur");
        }
        return demandeEspeceRepository.findAll().stream().map(demandeEspeceMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    @Transactional(readOnly = true)
    public List<DemandeEspeceDTO> findByWorkOrder(Long workOrderId) {
        log.debug("Request to get DemandeEspeces of WorkOrder : {}", workOrderId);
        assertNotClient();
        workOrderAclService.assertRead(workOrderId);
        return demandeEspeceRepository
            .findByWorkOrderIdOrderByDateDesc(workOrderId)
            .stream()
            .map(demandeEspeceMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    @Transactional(readOnly = true)
    public Optional<DemandeEspeceDTO> findOne(Long id) {
        log.debug("Request to get DemandeEspece : {}", id);
        assertNotClient();
        return demandeEspeceRepository
            .findById(id)
            .map(existing -> {
                workOrderAclService.assertRead(existing.getWorkOrderId());
                return demandeEspeceMapper.toDto(existing);
            });
    }

    public void delete(Long id) {
        log.debug("Request to delete DemandeEspece : {}", id);
        assertNotClient();
        demandeEspeceRepository
            .findById(id)
            .ifPresent(existing -> {
                workOrderAclService.assertWrite(existing.getWorkOrderId());
                assertEnCours(existing);
                demandeEspeceRepository.delete(existing);
            });
    }

    /** Un utilisateur ROLE_CLIENT n'a aucun accès aux demandes espèce. */
    private void assertNotClient() {
        if (SecurityUtils.hasCurrentUserThisAuthority(ROLE_CLIENT)) {
            throw new AccessDeniedException("Accès interdit aux demandes espèce");
        }
    }

    /** Une demande déjà traitée ne peut plus être modifiée ni supprimée. */
    private void assertEnCours(DemandeEspece demandeEspece) {
        if (!STATUT_EN_COURS.equals(demandeEspece.getStatut())) {
            throw new BadRequestAlertException("Seule une demande en cours peut être modifiée ou supprimée", ENTITY_NAME, "statutinvalide");
        }
    }
}
