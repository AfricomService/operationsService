package com.gpm.operations.service.dto;

import java.io.Serializable;
import java.util.List;

/**
 * Aggregated payload for WorkOrder detail and editor screens.
 * Consolidates all operationsService queries for a single WorkOrder into one HTTP round-trip.
 */
public class WorkOrderBundleDTO implements Serializable {

    private WorkOrderDTO workOrder;
    private List<WorkOrderPhaseOtDTO> phaseOts;
    private List<WorkOrderTechniciensDTO> techniciens;
    private List<WorkOrderVehiculeDTO> vehicules;
    private List<WorkOrderRessourceDTO> ressources;
    private List<WoArticlesDTO> woArticles;
    private List<MissionDTO> missions;
    private List<ParametrageDeplacementDTO> parametrages;
    private List<ParametreWODTO> parametresWO;
    private List<DemandeEspeceDTO> demandesEspece;
    private List<DepenseDiverseDTO> depensesDiverses;

    public WorkOrderDTO getWorkOrder() {
        return workOrder;
    }

    public void setWorkOrder(WorkOrderDTO workOrder) {
        this.workOrder = workOrder;
    }

    public List<WorkOrderPhaseOtDTO> getPhaseOts() {
        return phaseOts;
    }

    public void setPhaseOts(List<WorkOrderPhaseOtDTO> phaseOts) {
        this.phaseOts = phaseOts;
    }

    public List<WorkOrderTechniciensDTO> getTechniciens() {
        return techniciens;
    }

    public void setTechniciens(List<WorkOrderTechniciensDTO> techniciens) {
        this.techniciens = techniciens;
    }

    public List<WorkOrderVehiculeDTO> getVehicules() {
        return vehicules;
    }

    public void setVehicules(List<WorkOrderVehiculeDTO> vehicules) {
        this.vehicules = vehicules;
    }

    public List<WorkOrderRessourceDTO> getRessources() {
        return ressources;
    }

    public void setRessources(List<WorkOrderRessourceDTO> ressources) {
        this.ressources = ressources;
    }

    public List<WoArticlesDTO> getWoArticles() {
        return woArticles;
    }

    public void setWoArticles(List<WoArticlesDTO> woArticles) {
        this.woArticles = woArticles;
    }

    public List<MissionDTO> getMissions() {
        return missions;
    }

    public void setMissions(List<MissionDTO> missions) {
        this.missions = missions;
    }

    public List<ParametrageDeplacementDTO> getParametrages() {
        return parametrages;
    }

    public void setParametrages(List<ParametrageDeplacementDTO> parametrages) {
        this.parametrages = parametrages;
    }

    public List<ParametreWODTO> getParametresWO() {
        return parametresWO;
    }

    public void setParametresWO(List<ParametreWODTO> parametresWO) {
        this.parametresWO = parametresWO;
    }

    public List<DemandeEspeceDTO> getDemandesEspece() {
        return demandesEspece;
    }

    public void setDemandesEspece(List<DemandeEspeceDTO> demandesEspece) {
        this.demandesEspece = demandesEspece;
    }

    public List<DepenseDiverseDTO> getDepensesDiverses() {
        return depensesDiverses;
    }

    public void setDepensesDiverses(List<DepenseDiverseDTO> depensesDiverses) {
        this.depensesDiverses = depensesDiverses;
    }
}
