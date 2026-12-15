package wildliferescue.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import wildliferescue.exception.RescueSystemException;
import wildliferescue.service.IncidentManager;

public class RescueCoordinator {
    private final String coordinatorId;
    private final String name;
    private final IncidentManager incidentManager;
    private final List<RescueIncident> handledIncidents = new ArrayList<>();

    public RescueCoordinator(String coordinatorId, String name, IncidentManager incidentManager) {
        this.coordinatorId = coordinatorId;
        this.name = name;
        this.incidentManager = incidentManager;
    }

    public void registerTeam(RescueTeam team) throws RescueSystemException {
        incidentManager.registerTeam(team);
    }

    public void assessIncidentPriority(String incidentId) throws RescueSystemException {
        incidentManager.assessIncidentPriority(incidentId);
        markHandled(incidentId);
    }

    public List<RescueTeam> searchTeams(String incidentId) throws RescueSystemException {
        return incidentManager.searchAvailableTeams(incidentId);
    }

    public void assignTeam(String incidentId, String teamId) throws RescueSystemException {
        incidentManager.assignTeam(incidentId, teamId);
        markHandled(incidentId);
    }

    public void addHandledIncident(RescueIncident incident) {
        handledIncidents.add(incident);
        incident.setHandledBy(this);
    }

    public List<RescueIncident> getHandledIncidents() {
        return Collections.unmodifiableList(handledIncidents);
    }

    public String getCoordinatorId() {
        return coordinatorId;
    }

    public String getName() {
        return name;
    }

    private void markHandled(String incidentId) {
        RescueIncident incident = incidentManager.findIncidentById(incidentId);
        if (incident != null && !handledIncidents.contains(incident)) {
            addHandledIncident(incident);
        }
    }
}