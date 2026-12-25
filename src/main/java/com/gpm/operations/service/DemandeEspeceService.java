package com.gpm.operations.service;

import com.gpm.operations.domain.DemandeEspece;
import com.gpm.operations.domain.MotifDemandeEspece;
import com.gpm.operations.repository.DemandeEspeceRepository;
import com.gpm.operations.repository.MotifDemandeEspeceRepository;
import com.gpm.operations.security.AuthoritiesConstants;
import com.gpm.operations.security.SecurityUtils;
import com.gpm.operations.service.dto.DemandeEspeceDTO;
import com.gpm.operations.service.mapper.DemandeEspeceMapper;
import com.gpm.operations.web.rest.errors.BadRequestAlertException;
import java.time.ZonedDateTime;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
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
    public static final String STATUT_ANNULE = "ANNULE";
    public static final String STATUT_VALIDE = "VALIDE";
    private static final String ROLE_CLIENT = "ROLE_CLIENT";
    private static final String ENTITY_NAME = "operationsServiceDemandeEspece";

    private final Logger log = LoggerFactory.getLogger(DemandeEspeceService.class);

    private final DemandeEspeceRepository demandeEspeceRepository;

    private final DemandeEspeceMapper demandeEspeceMapper;

    private final WorkOrderAclService workOrderAclService;

    private final MotifDemandeEspeceRepository motifDemandeEspeceRepository;

    public DemandeEspeceService(
        DemandeEspeceRepository demandeEspeceRepository,
        DemandeEspeceMapper demandeEspeceMapper,
        WorkOrderAclService workOrderAclService,
        MotifDemandeEspeceRepository motifDemandeEspeceRepository
    ) {
        this.demandeEspeceRepository = demandeEspeceRepository;
        this.demandeEspeceMapper = demandeEspeceMapper;
        this.workOrderAclService = workOrderAclService;
        this.motifDemandeEspeceRepository = motifDemandeEspeceRepository;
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
        demandeEspeceDTO.setMotif(resolveMotif(demandeEspeceDTO.getMotif()));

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
        existing.setMotif(resolveMotif(demandeEspeceDTO.getMotif()));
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
                if (demandeEspeceDTO.getMotif() != null) {
                    demandeEspeceDTO.setMotif(resolveMotif(demandeEspeceDTO.getMotif()));
                }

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
            .findByWorkOrderIdAndStatutNotOrderByDateDesc(workOrderId, STATUT_ANNULE)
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

    /**
     * Suppression logique : la demande n'est pas effacée, son statut passe à ANNULE.
     */
    public void delete(Long id) {
        log.debug("Request to cancel DemandeEspece : {}", id);
        assertNotClient();
        demandeEspeceRepository
            .findById(id)
            .ifPresent(existing -> {
                workOrderAclService.assertWrite(existing.getWorkOrderId());
                assertEnCours(existing);
                existing.setStatut(STATUT_ANNULE);
                demandeEspeceRepository.save(existing);
            });
    }

    /**
     * Validation : le statut passe de ENCOURS à VALIDER.
     */
    public DemandeEspeceDTO valider(Long id) {
        log.debug("Request to validate DemandeEspece : {}", id);
        assertNotClient();
        assertCanValider();
        DemandeEspece existing = demandeEspeceRepository
            .findById(id)
            .orElseThrow(() -> new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));

        workOrderAclService.assertWrite(existing.getWorkOrderId());
        assertEnCours(existing);

        existing.setStatut(STATUT_VALIDE);
        return demandeEspeceMapper.toDto(demandeEspeceRepository.save(existing));
    }

    /**
     * Reconstruit le JSON du motif à partir de l'id reçu : le nom est relu en base,
     * la valeur envoyée par le client n'est jamais stockée telle quelle.
     */
    private Map<String, Object> resolveMotif(Map<String, Object> motif) {
        Object rawId = motif == null ? null : motif.get("id");
        if (rawId == null) {
            throw new BadRequestAlertException("Le motif est obligatoire", ENTITY_NAME, "motifrequis");
        }

        Long motifId;
        try {
            motifId = rawId instanceof Number ? ((Number) rawId).longValue() : Long.valueOf(String.valueOf(rawId));
        } catch (NumberFormatException e) {
            throw new BadRequestAlertException("Motif invalide", ENTITY_NAME, "motifinvalide");
        }

        MotifDemandeEspece motifEntity = motifDemandeEspeceRepository
            .findById(motifId)
            .orElseThrow(() -> new BadRequestAlertException("Motif introuvable", ENTITY_NAME, "motifintrouvable"));

        if (!"Demande Espece".equals(motifEntity.getCategory())) {
            throw new BadRequestAlertException("Ce motif n'est pas un motif de demande espèce", ENTITY_NAME, "motifcategorie");
        }

        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("id", motifEntity.getId());
        snapshot.put("nom", motifEntity.getNom());
        return snapshot;
    }

    /** Un utilisateur ROLE_CLIENT n'a aucun accès aux demandes espèce. */
    private void assertNotClient() {
        if (SecurityUtils.hasCurrentUserThisAuthority(ROLE_CLIENT)) {
            throw new AccessDeniedException("Accès interdit aux demandes espèce");
        }
    }

    /** La validation exige le rôle CAN_VALIDER_DEMANDE_FINANCIERE. */
    private void assertCanValider() {
        if (!SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.CAN_VALIDER_DEMANDE_FINANCIERE)) {
            throw new AccessDeniedException("Vous n'êtes pas autorisé à valider une demande espèce");
        }
    }

    /** Une demande déjà traitée ne peut plus être modifiée ni supprimée. */
    private void assertEnCours(DemandeEspece demandeEspece) {
        if (!STATUT_EN_COURS.equals(demandeEspece.getStatut())) {
            throw new BadRequestAlertException("Seule une demande en cours peut être modifiée ou supprimée", ENTITY_NAME, "statutinvalide");
        }
    }
}
