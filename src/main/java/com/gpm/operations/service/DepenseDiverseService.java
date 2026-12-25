package com.gpm.operations.service;

import com.gpm.operations.domain.DepenseDiverse;
import com.gpm.operations.repository.DepenseDiverseRepository;
import com.gpm.operations.security.AuthoritiesConstants;
import com.gpm.operations.security.SecurityUtils;
import com.gpm.operations.service.dto.DepenseDiverseDTO;
import com.gpm.operations.service.mapper.DepenseDiverseMapper;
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
import com.gpm.operations.domain.MotifDemandeEspece;
import com.gpm.operations.repository.MotifDemandeEspeceRepository;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Service Implementation for managing {@link DepenseDiverse}.
 */
@Service
@Transactional
public class DepenseDiverseService {

    public static final String STATUT_EN_COURS = "ENCOURS";
    public static final String STATUT_ANNULE = "ANNULE";
    public static final String STATUT_VALIDE = "VALIDE";
    private static final String ROLE_CLIENT = "ROLE_CLIENT";
    private static final String ENTITY_NAME = "operationsServiceDepenseDiverse";

    private final Logger log = LoggerFactory.getLogger(DepenseDiverseService.class);

    private final DepenseDiverseRepository depenseDiverseRepository;

    private final DepenseDiverseMapper depenseDiverseMapper;

    private final WorkOrderAclService workOrderAclService;

    private final MotifDemandeEspeceRepository motifDemandeEspeceRepository;

    public DepenseDiverseService(
        DepenseDiverseRepository depenseDiverseRepository,
        DepenseDiverseMapper depenseDiverseMapper,
        WorkOrderAclService workOrderAclService,
        MotifDemandeEspeceRepository motifDemandeEspeceRepository
    ) {
        this.depenseDiverseRepository = depenseDiverseRepository;
        this.depenseDiverseMapper = depenseDiverseMapper;
        this.workOrderAclService = workOrderAclService;
        this.motifDemandeEspeceRepository = motifDemandeEspeceRepository;
    }

    /** Crée une dépense : statut et date sont imposés par le serveur. */
    public DepenseDiverseDTO create(DepenseDiverseDTO depenseDiverseDTO) {
        log.debug("Request to create DepenseDiverse : {}", depenseDiverseDTO);
        assertNotClient();
        if (depenseDiverseDTO.getWorkOrderId() == null) {
            throw new BadRequestAlertException("Le work order est obligatoire", ENTITY_NAME, "workorderrequis");
        }
        workOrderAclService.assertWrite(depenseDiverseDTO.getWorkOrderId());

        depenseDiverseDTO.setId(null);
        depenseDiverseDTO.setStatut(STATUT_EN_COURS);
        depenseDiverseDTO.setDate(ZonedDateTime.now());
        depenseDiverseDTO.setMotif(resolveMotif(depenseDiverseDTO.getMotif()));

        DepenseDiverse depenseDiverse = depenseDiverseMapper.toEntity(depenseDiverseDTO);
        depenseDiverse = depenseDiverseRepository.save(depenseDiverse);
        return depenseDiverseMapper.toDto(depenseDiverse);
    }

    /** Met à jour montant et motif uniquement. */
    public DepenseDiverseDTO update(DepenseDiverseDTO depenseDiverseDTO) {
        log.debug("Request to update DepenseDiverse : {}", depenseDiverseDTO);
        assertNotClient();
        DepenseDiverse existing = depenseDiverseRepository
            .findById(depenseDiverseDTO.getId())
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));

        workOrderAclService.assertWrite(existing.getWorkOrderId());
        assertEnCours(existing);

        existing.setMontant(depenseDiverseDTO.getMontant());
        existing.setMotif(resolveMotif(depenseDiverseDTO.getMotif()));
        existing.setBeneficiaireId(depenseDiverseDTO.getBeneficiaireId());

        return depenseDiverseMapper.toDto(depenseDiverseRepository.save(existing));
    }

    public Optional<DepenseDiverseDTO> partialUpdate(DepenseDiverseDTO depenseDiverseDTO) {
        log.debug("Request to partially update DepenseDiverse : {}", depenseDiverseDTO);
        assertNotClient();

        return depenseDiverseRepository
            .findById(depenseDiverseDTO.getId())
            .map(existing -> {
                workOrderAclService.assertWrite(existing.getWorkOrderId());
                assertEnCours(existing);

                // Champs gérés par le serveur : null = ignoré par le mapper
                depenseDiverseDTO.setWorkOrderId(null);
                depenseDiverseDTO.setStatut(null);
                depenseDiverseDTO.setDate(null);
                if (depenseDiverseDTO.getMotif() != null) {
                    depenseDiverseDTO.setMotif(resolveMotif(depenseDiverseDTO.getMotif()));
                }

                depenseDiverseMapper.partialUpdate(existing, depenseDiverseDTO);
                return existing;
            })
            .map(depenseDiverseRepository::save)
            .map(depenseDiverseMapper::toDto);
    }

    /** Toutes les dépenses : réservé à l'ADMIN. */
    @Transactional(readOnly = true)
    public List<DepenseDiverseDTO> findAll() {
        log.debug("Request to get all DepenseDiverses");
        if (!SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN)) {
            throw new AccessDeniedException("Accès réservé à l'administrateur");
        }
        return depenseDiverseRepository
            .findAll()
            .stream()
            .map(depenseDiverseMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    @Transactional(readOnly = true)
    public List<DepenseDiverseDTO> findByWorkOrder(Long workOrderId) {
        log.debug("Request to get DepenseDiverses of WorkOrder : {}", workOrderId);
        assertNotClient();
        workOrderAclService.assertRead(workOrderId);
        return depenseDiverseRepository
            .findByWorkOrderIdAndStatutNotOrderByDateDesc(workOrderId, STATUT_ANNULE)
            .stream()
            .map(depenseDiverseMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    @Transactional(readOnly = true)
    public Optional<DepenseDiverseDTO> findOne(Long id) {
        log.debug("Request to get DepenseDiverse : {}", id);
        assertNotClient();
        return depenseDiverseRepository
            .findById(id)
            .map(existing -> {
                workOrderAclService.assertRead(existing.getWorkOrderId());
                return depenseDiverseMapper.toDto(existing);
            });
    }

    /** Suppression logique : le statut passe à ANNULE. */
    public void delete(Long id) {
        log.debug("Request to cancel DepenseDiverse : {}", id);
        assertNotClient();
        depenseDiverseRepository
            .findById(id)
            .ifPresent(existing -> {
                workOrderAclService.assertWrite(existing.getWorkOrderId());
                assertEnCours(existing);
                existing.setStatut(STATUT_ANNULE);
                depenseDiverseRepository.save(existing);
            });
    }

    /** Validation : ENCOURS -> VALIDE. */
    public DepenseDiverseDTO valider(Long id) {
        log.debug("Request to validate DepenseDiverse : {}", id);
        assertNotClient();
        assertCanValider();
        DepenseDiverse existing = depenseDiverseRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));

        workOrderAclService.assertWrite(existing.getWorkOrderId());
        assertEnCours(existing);

        existing.setStatut(STATUT_VALIDE);
        return depenseDiverseMapper.toDto(depenseDiverseRepository.save(existing));
    }

    private Map<String, Object> resolveMotif(Map<String, Object> motif) {
        Object rawId = motif == null ? null : motif.get("id");
        if (rawId == null) {
            throw new BadRequestAlertException("Le motif est obligatoire", ENTITY_NAME, "motifrequis");
        }

        Long motifId;
        try {
            motifId = Long.valueOf(String.valueOf(rawId));
        } catch (NumberFormatException e) {
            throw new BadRequestAlertException("Motif invalide", ENTITY_NAME, "motifinvalide");
        }

        MotifDemandeEspece motifEntity = motifDemandeEspeceRepository
            .findById(motifId)
            .orElseThrow(() -> new BadRequestAlertException("Motif introuvable", ENTITY_NAME, "motifintrouvable"));

        if (!"Depense Diverse".equals(motifEntity.getCategory())) {
            throw new BadRequestAlertException("Ce motif n'est pas un motif de dépense diverse", ENTITY_NAME, "motifcategorie");
        }

        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("id", motifEntity.getId());
        snapshot.put("nom", motifEntity.getNom());
        return snapshot;
    }

    private void assertNotClient() {
        if (SecurityUtils.hasCurrentUserThisAuthority(ROLE_CLIENT)) {
            throw new AccessDeniedException("Accès interdit aux dépenses diverses");
        }
    }

    /** La validation exige le rôle CAN_VALIDER_DEMANDE_FINANCIERE. */
    private void assertCanValider() {
        if (!SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.CAN_VALIDER_DEMANDE_FINANCIERE)) {
            throw new AccessDeniedException("Vous n'êtes pas autorisé à valider une dépense diverse");
        }
    }

    private void assertEnCours(DepenseDiverse depenseDiverse) {
        if (!STATUT_EN_COURS.equals(depenseDiverse.getStatut())) {
            throw new BadRequestAlertException("Seule une dépense en cours peut être modifiée ou supprimée", ENTITY_NAME, "statutinvalide");
        }
    }
}
