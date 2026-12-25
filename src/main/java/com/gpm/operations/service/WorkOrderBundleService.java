package com.gpm.operations.service;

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
import com.gpm.operations.security.AuthoritiesConstants;
import com.gpm.operations.security.SecurityUtils;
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
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Loads a WorkOrder and all of its local operationsService child data in one transaction/HTTP round-trip.
 */
@Service
@Transactional(readOnly = true)
public class WorkOrderBundleService {

    private static final String STATUT_ANNULE = "ANNULE";
    private static final String ROLE_CLIENT = "ROLE_CLIENT";

    private final WorkOrderService workOrderService;
    private final WorkOrderPhaseOtRepository workOrderPhaseOtRepository;
    private final WorkOrderPhaseOtMapper workOrderPhaseOtMapper;
    private final WorkOrderTechniciensRepository workOrderTechniciensRepository;
    private final WorkOrderTechniciensMapper workOrderTechniciensMapper;
    private final WorkOrderVehiculeRepository workOrderVehiculeRepository;
    private final WorkOrderVehiculeMapper workOrderVehiculeMapper;
    private final WorkOrderRessourceRepository workOrderRessourceRepository;
    private final WorkOrderRessourceMapper workOrderRessourceMapper;
    private final WoArticlesRepository woArticlesRepository;
    private final WoArticlesMapper woArticlesMapper;
    private final MissionRepository missionRepository;
    private final MissionMapper missionMapper;
    private final ParametrageDeplacementRepository parametrageDeplacementRepository;
    private final ParametrageDeplacementMapper parametrageDeplacementMapper;
    private final ParametreWORepository parametreWORepository;
    private final ParametreWOMapper parametreWOMapper;
    private final DemandeEspeceRepository demandeEspeceRepository;
    private final DemandeEspeceMapper demandeEspeceMapper;
    private final DepenseDiverseRepository depenseDiverseRepository;
    private final DepenseDiverseMapper depenseDiverseMapper;

    public WorkOrderBundleService(
        WorkOrderService workOrderService,
        WorkOrderPhaseOtRepository workOrderPhaseOtRepository,
        WorkOrderPhaseOtMapper workOrderPhaseOtMapper,
        WorkOrderTechniciensRepository workOrderTechniciensRepository,
        WorkOrderTechniciensMapper workOrderTechniciensMapper,
        WorkOrderVehiculeRepository workOrderVehiculeRepository,
        WorkOrderVehiculeMapper workOrderVehiculeMapper,
        WorkOrderRessourceRepository workOrderRessourceRepository,
        WorkOrderRessourceMapper workOrderRessourceMapper,
        WoArticlesRepository woArticlesRepository,
        WoArticlesMapper woArticlesMapper,
        MissionRepository missionRepository,
        MissionMapper missionMapper,
        ParametrageDeplacementRepository parametrageDeplacementRepository,
        ParametrageDeplacementMapper parametrageDeplacementMapper,
        ParametreWORepository parametreWORepository,
        ParametreWOMapper parametreWOMapper,
        DemandeEspeceRepository demandeEspeceRepository,
        DemandeEspeceMapper demandeEspeceMapper,
        DepenseDiverseRepository depenseDiverseRepository,
        DepenseDiverseMapper depenseDiverseMapper
    ) {
        this.workOrderService = workOrderService;
        this.workOrderPhaseOtRepository = workOrderPhaseOtRepository;
        this.workOrderPhaseOtMapper = workOrderPhaseOtMapper;
        this.workOrderTechniciensRepository = workOrderTechniciensRepository;
        this.workOrderTechniciensMapper = workOrderTechniciensMapper;
        this.workOrderVehiculeRepository = workOrderVehiculeRepository;
        this.workOrderVehiculeMapper = workOrderVehiculeMapper;
        this.workOrderRessourceRepository = workOrderRessourceRepository;
        this.workOrderRessourceMapper = workOrderRessourceMapper;
        this.woArticlesRepository = woArticlesRepository;
        this.woArticlesMapper = woArticlesMapper;
        this.missionRepository = missionRepository;
        this.missionMapper = missionMapper;
        this.parametrageDeplacementRepository = parametrageDeplacementRepository;
        this.parametrageDeplacementMapper = parametrageDeplacementMapper;
        this.parametreWORepository = parametreWORepository;
        this.parametreWOMapper = parametreWOMapper;
        this.demandeEspeceRepository = demandeEspeceRepository;
        this.demandeEspeceMapper = demandeEspeceMapper;
        this.depenseDiverseRepository = depenseDiverseRepository;
        this.depenseDiverseMapper = depenseDiverseMapper;
    }

    public Optional<WorkOrderBundleDTO> getBundle(Long workOrderId) {
        Optional<WorkOrderDTO> woOpt = workOrderService.findOne(workOrderId);
        if (woOpt.isEmpty()) {
            return Optional.empty();
        }

        WorkOrderBundleDTO bundle = new WorkOrderBundleDTO();
        bundle.setWorkOrder(woOpt.orElseThrow());
        bundle.setPhaseOts(
            workOrderPhaseOtRepository.findByWorkOrderId(workOrderId).stream().map(workOrderPhaseOtMapper::toDto).collect(Collectors.toList())
        );
        bundle.setTechniciens(
            workOrderTechniciensRepository
                .findByWorkOrderId(workOrderId)
                .stream()
                .map(workOrderTechniciensMapper::toDto)
                .collect(Collectors.toList())
        );
        bundle.setVehicules(
            workOrderVehiculeRepository
                .findByWorkOrderId(workOrderId)
                .stream()
                .map(workOrderVehiculeMapper::toDto)
                .collect(Collectors.toList())
        );
        bundle.setRessources(
            workOrderRessourceRepository
                .findByWorkOrderId(workOrderId)
                .stream()
                .map(workOrderRessourceMapper::toDto)
                .collect(Collectors.toList())
        );

        List<WoArticlesDTO> woArticles = woArticlesRepository
            .findAllByWoId(workOrderId)
            .stream()
            .map(woArticlesMapper::toDto)
            .collect(Collectors.toList());
        if (!SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.CAN_SEE_PRICE)) {
            woArticles.forEach(dto -> {
                dto.setPrixArticle(null);
                dto.setPrixArticleHT(null);
            });
        }
        bundle.setWoArticles(woArticles);

        bundle.setMissions(missionRepository.findByWorkorderId(workOrderId).stream().map(missionMapper::toDto).collect(Collectors.toList()));
        bundle.setParametrages(
            parametrageDeplacementRepository
                .findByWorkOrderIdOrderByDateAsc(workOrderId)
                .stream()
                .map(parametrageDeplacementMapper::toDto)
                .collect(Collectors.toList())
        );
        bundle.setParametresWO(
            parametreWORepository.findAll().stream().map(parametreWOMapper::toDto).collect(Collectors.toList())
        );

        boolean isClient = SecurityUtils.hasCurrentUserThisAuthority(ROLE_CLIENT);
        if (isClient) {
            bundle.setDemandesEspece(Collections.emptyList());
            bundle.setDepensesDiverses(Collections.emptyList());
        } else {
            bundle.setDemandesEspece(
                demandeEspeceRepository
                    .findByWorkOrderIdAndStatutNotOrderByDateDesc(workOrderId, STATUT_ANNULE)
                    .stream()
                    .map(demandeEspeceMapper::toDto)
                    .collect(Collectors.toList())
            );
            bundle.setDepensesDiverses(
                depenseDiverseRepository
                    .findByWorkOrderIdAndStatutNotOrderByDateDesc(workOrderId, STATUT_ANNULE)
                    .stream()
                    .map(depenseDiverseMapper::toDto)
                    .collect(Collectors.toList())
            );
        }

        return Optional.of(bundle);
    }
}
