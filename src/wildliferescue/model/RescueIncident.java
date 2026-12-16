package wildliferescue.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RescueIncident implements CsvRecord {
    private String incidentId;
    private final String location;
    private final boolean immediateDanger;
    private LocalDateTime reportedTime;
    private final List<String> requiredSkills = new ArrayList<>();
    private int priorityScore;
    private PriorityLevel priorityLevel;
    private IncidentStatus status;

    private final Animal animal;                       
    private final Reporter reporter;
    private final List<Equipment> requiredEquipment;
    private RescueTeam assignedTeam;
    private RescueCoordinator handledBy;               // association (0..1)

    public RescueIncident(String incidentId, Animal animal, String location,
                          boolean immediateDanger, Reporter reporter,
                          List<Equipment> requiredEquipment) {
        this.incidentId = incidentId;
        this.animal = animal;
        this.location = location;
        this.immediateDanger = immediateDanger;
        this.reporter = reporter;
        this.requiredEquipment = (requiredEquipment == null)
                ? new ArrayList<>() : new ArrayList<>(requiredEquipment);
        this.status = IncidentStatus.REPORTED;
        this.reportedTime = LocalDateTime.now();
    }

    public void updateStatus(IncidentStatus newStatus) {
        this.status = newStatus;
    }

    public void assignTeam(RescueTeam team) {
        this.assignedTeam = team;
        this.status = IncidentStatus.ASSIGNED;
    }

    public void setPriority(int score, PriorityLevel level) {
        this.priorityScore = score;
        this.priorityLevel = level;
    }

    public List<Equipment> getRequiredEquipment() {
        return Collections.unmodifiableList(requiredEquipment);
    }

    @Override
    public String toCsvLine() {
        boolean staff = reporter instanceof StaffReporter;
        return String.join(",", incidentId, animal.getAnimalType().name(), animal.getCondition().name(),
                String.valueOf(animal.getNumberOfAnimals()), CsvRecord.clean(location),
                immediateDanger ? "Yes" : "No", reporter.getReporterType(),
                CsvRecord.clean(reporter.getName()), CsvRecord.clean(reporter.getContactNumber()),
                staff ? CsvRecord.clean(((StaffReporter) reporter).getStaffId()) : "",
                CsvRecord.joinList(requiredEquipment.stream().map(Equipment::getName).toList()),
                CsvRecord.joinList(requiredSkills), status.name(),
                assignedTeam == null ? "" : assignedTeam.getTeamId(), reportedTime.toString());
    }

    public List<String> getRequiredSkills() {
        return Collections.unmodifiableList(requiredSkills);
    }

    public void addRequiredSkill(String skill) {
        if (skill != null && !skill.isBlank()) {
            requiredSkills.add(skill.trim());
        }
    }

    public void setReportedTime(LocalDateTime time) {
        this.reportedTime = time;
    }

    public String getIncidentId() {
        return incidentId;
    }

    public void setIncidentId(String incidentId) {
        this.incidentId = incidentId;
    }

    public Animal getAnimal() {
        return animal;
    }

    public Reporter getReporter() {
        return reporter;
    }

    public String getLocation() {
        return location;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public LocalDateTime getReportedTime() {
        return reportedTime;
    }

    public int getPriorityScore() {
        return priorityScore;
    }

    public PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public RescueTeam getAssignedTeam() {
        return assignedTeam;
    }

    public RescueCoordinator getHandledBy() {
        return handledBy;
    }

    public void setHandledBy(RescueCoordinator coordinator) {
        this.handledBy = coordinator;
    }

    @Override
    public String toString() {
        return incidentId + " | " + animal + " | " + location + " | " + status;
    }
}

