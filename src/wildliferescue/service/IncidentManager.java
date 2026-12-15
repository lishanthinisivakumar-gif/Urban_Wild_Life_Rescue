package wildliferescue.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import wildliferescue.exception.*;
import wildliferescue.model.*;

public class IncidentManager {
    private final List<RescueIncident> incidents = new ArrayList<>();
    private final List<RescueTeam> teams = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);
    private final PriorityCalculator priorityCalculator;
    private final TeamMatcher teamMatcher;

    public IncidentManager(PriorityCalculator priorityCalculator, TeamMatcher teamMatcher) {
        this.priorityCalculator = priorityCalculator;
        this.teamMatcher = teamMatcher;
    }

    // ------------------------------------------------------------------
    // Incidents
    // ------------------------------------------------------------------

    /**
     * Use case: Report Incident.
     * Validates the details, generates an ID if needed, assesses priority, stores the incident.
     * @return the incident ID
     */
    public synchronized String reportIncident(RescueIncident incident)
            throws RescueSystemException {
        validateIncident(incident);
        if (incident.getIncidentId() == null || incident.getIncidentId().isBlank()) {
            incident.setIncidentId(generateIncidentId());
        }
        priorityCalculator.assignPriority(incident);
        incidents.add(incident);
        return incident.getIncidentId();
    }

    public void validateIncident(RescueIncident incident)
            throws InvalidAnimalTypeException, MissingLocationException,
                   InvalidIncidentException, DuplicateIncidentException {
        if (incident == null) {
            throw new InvalidIncidentException("Incident details are missing.");
        }
        if (incident.getAnimal() == null || !incident.getAnimal().isValidType()) {
            throw new InvalidAnimalTypeException("Animal type is missing or invalid.");
        }
        if (incident.getAnimal().getCondition() == null) {
            throw new InvalidIncidentException("Animal condition is required.");
        }
        if (incident.getAnimal().getNumberOfAnimals() <= 0) {
            throw new InvalidIncidentException("Number of animals must be greater than 0.");
        }
        if (incident.getLocation() == null || incident.getLocation().isBlank()) {
            throw new MissingLocationException("Location is required.");
        }
        if (incident.getReporter() == null
                || incident.getReporter().getContactNumber() == null
                || incident.getReporter().getContactNumber().isBlank()) {
            throw new InvalidIncidentException("Reporter contact details are required.");
        }
        String id = incident.getIncidentId();
        if (id != null && !id.isBlank() && findIncidentById(id) != null) {
            throw new DuplicateIncidentException("Incident ID already exists: " + id);
        }
    }

    public String generateIncidentId() {
        String id;
        do {
            id = String.format("INC-%03d", idCounter.getAndIncrement());
        } while (findIncidentById(id) != null);
        return id;
    }

    public void assessIncidentPriority(String incidentId) throws RescueSystemException {
        RescueIncident incident = findIncidentById(incidentId);
        if (incident == null) {
            throw new IncidentNotFoundException("No incident with ID " + incidentId);
        }
        priorityCalculator.assignPriority(incident);
    }

    /** @return the incident, or null if there is no incident with that ID */
    public RescueIncident findIncidentById(String incidentId) {
        for (RescueIncident incident : incidents) {
            if (incident.getIncidentId().equalsIgnoreCase(incidentId)) {
                return incident;
            }
        }
        return null;
    }

    public List<RescueIncident> getIncidents() {
        return Collections.unmodifiableList(incidents);
    }

    public List<RescueIncident> getIncidentsByPriority() {
        List<RescueIncident> sorted = new ArrayList<>(incidents);
        sorted.sort(Comparator
                .comparing(RescueIncident::getPriorityLevel,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Comparator.comparingInt(RescueIncident::getPriorityScore).reversed())
                .thenComparing(RescueIncident::getReportedTime));
        return sorted;
    }

    // ------------------------------------------------------------------
    // Rescue teams
    // ------------------------------------------------------------------

    public synchronized void registerTeam(RescueTeam team) throws InvalidTeamException {
        validateTeam(team);
        teams.add(team);
    }

    public void validateTeam(RescueTeam team) throws InvalidTeamException {
        if (team == null) {
            throw new InvalidTeamException("Team details are missing.");
        }
        if (team.getTeamId() == null || team.getTeamId().isBlank()) {
            throw new InvalidTeamException("Team ID is required.");
        }
        if (team.getMembers().isEmpty()) {
            throw new InvalidTeamException("A team needs at least one member.");
        }
        if (team.getAnimalCategories().isEmpty()) {
            throw new InvalidTeamException("A team must handle at least one animal category.");
        }
        if (team.getStatus() == null) {
            throw new InvalidTeamException("Team status is required.");
        }
        if (team.getMaxSimultaneousIncidents() <= 0) {
            throw new InvalidTeamException("Maximum simultaneous incidents must be greater than 0.");
        }
        if (findTeamById(team.getTeamId()) != null) {
            throw new InvalidTeamException("Team ID already exists: " + team.getTeamId());
        }
    }

    /** @return the team, or null if there is no team with that ID */
    public RescueTeam findTeamById(String teamId) {
        for (RescueTeam team : teams) {
            if (team.getTeamId().equalsIgnoreCase(teamId)) {
                return team;
            }
        }
        return null;
    }

    public List<RescueTeam> getTeams() {
        return Collections.unmodifiableList(teams);
    }

    public synchronized List<RescueTeam> searchAvailableTeams(String incidentId)
            throws RescueSystemException {
        RescueIncident incident = findIncidentById(incidentId);
        if (incident == null) {
            throw new IncidentNotFoundException("No incident with ID " + incidentId);
        }
        List<RescueTeam> suitable = teamMatcher.findSuitableTeams(incident, teams);
        if (suitable.isEmpty()) {
            markPending(incident);
        }
        return suitable;
    }

    public void markPending(RescueIncident incident) {
        incident.updateStatus(IncidentStatus.PENDING_ASSIGNMENT);
    }
    
    // ------------------------------------------------------------------
    // Assigning teams and updating status
    // ------------------------------------------------------------------

    /** Use case: Assign Rescue Team. */
    public synchronized void assignTeam(String incidentId, String teamId)
            throws RescueSystemException {
        RescueIncident incident = findIncidentById(incidentId);
        if (incident == null) {
            throw new IncidentNotFoundException("No incident with ID " + incidentId);
        }
        RescueTeam team = findTeamById(teamId);
        if (team == null) {
            throw new InvalidTeamException("No team with ID " + teamId);
        }
        if (incident.getAssignedTeam() != null) {
            throw new InvalidIncidentException("Incident " + incidentId
                    + " is already assigned to team " + incident.getAssignedTeam().getTeamId());
        }
        if (!team.isAvailable()) {
            throw new TeamUnavailableException("Team " + teamId + " is not available.");
        }
        AnimalType type = incident.getAnimal().getAnimalType();
        if (!team.canHandle(type)) {
            throw new InvalidTeamException("Team " + teamId + " cannot handle " + type + ".");
        }
        for (Equipment needed : incident.getRequiredEquipment()) {
            if (!team.hasEquipment(needed)) {
                throw new MissingEquipmentException(
                        "Team " + teamId + " does not have required equipment: " + needed.getName());
            }
        }
        incident.assignTeam(team);
        team.increaseWorkload();
        if (!team.hasCapacity()) {
            team.setStatus(TeamStatus.ASSIGNED);
        }
    }

    public synchronized void updateIncidentStatus(String incidentId, IncidentStatus newStatus)
            throws RescueSystemException {
        RescueIncident incident = findIncidentById(incidentId);
        if (incident == null) {
            throw new IncidentNotFoundException("No incident with ID " + incidentId);
        }
        if (newStatus == null) {
            throw new InvalidIncidentException("A new status is required.");
        }
        RescueTeam team = incident.getAssignedTeam();
        if (team == null) {
            if (newStatus == IncidentStatus.IN_PROGRESS || newStatus == IncidentStatus.COMPLETED) {
                throw new InvalidIncidentException(
                        "Incident " + incidentId + " has no assigned team yet.");
            }
            incident.updateStatus(newStatus);
        } else {
            team.updateStatus(incident, newStatus);
        }
    }

    public List<RescueIncident> getPendingIncidents() {
        return getIncidentsWithStatus(IncidentStatus.PENDING_ASSIGNMENT);
    }

    public List<RescueIncident> getCompletedIncidents() {
        return getIncidentsWithStatus(IncidentStatus.COMPLETED);
    }

    private List<RescueIncident> getIncidentsWithStatus(IncidentStatus status) {
        List<RescueIncident> result = new ArrayList<>();
        for (RescueIncident incident : incidents) {
            if (incident.getStatus() == status) {
                result.add(incident);
            }
        }
        return result;
    }
}