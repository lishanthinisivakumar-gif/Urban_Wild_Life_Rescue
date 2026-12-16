package wildliferescue.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RescueTeam implements CsvRecord {
    private final String teamId;
    private final List<String> members;
    private final List<AnimalType> animalCategories;
    private final List<String> rescueSkills;
    private final List<Equipment> equipment;
    private final int maxSimultaneousIncidents;
    private TeamStatus status;
    private int currentWorkload;

    public RescueTeam(String teamId, List<String> members, List<AnimalType> animalCategories,
                      List<String> rescueSkills, List<Equipment> equipment,
                      TeamStatus status, int maxSimultaneousIncidents) {
        this.teamId = teamId;
        this.members = new ArrayList<>(members);
        this.animalCategories = new ArrayList<>(animalCategories);
        this.rescueSkills = new ArrayList<>(rescueSkills);
        this.equipment = (equipment == null) ? new ArrayList<>() : new ArrayList<>(equipment);
        this.status = status;
        this.maxSimultaneousIncidents = maxSimultaneousIncidents;
        this.currentWorkload = 0;
    }

    public boolean isAvailable() {
        return status == TeamStatus.AVAILABLE && hasCapacity();
    }

    public boolean canHandle(AnimalType type) {
        return animalCategories.contains(type);
    }

    public boolean hasEquipment(Equipment required) {
        for (Equipment e : equipment) {
            if (e.getName().equalsIgnoreCase(required.getName())) {
                return true;
            }
        }
        return false;
    }

    public boolean hasCapacity() {
        return currentWorkload < maxSimultaneousIncidents;
    }

    public void increaseWorkload() {
        currentWorkload++;
    }

    public void decreaseWorkload() {
        if (currentWorkload > 0) {
            currentWorkload--;
        }
    }

    public void updateStatus(RescueIncident incident, IncidentStatus newStatus) {
        incident.updateStatus(newStatus);
        if (newStatus == IncidentStatus.COMPLETED) {
            decreaseWorkload();
            if (status == TeamStatus.ASSIGNED && hasCapacity()) {
                status = TeamStatus.AVAILABLE;
            }
        }
    }

    @Override
    public String toCsvLine() {
        return String.join(",", CsvRecord.clean(teamId), CsvRecord.joinList(members),
                CsvRecord.joinList(animalCategories.stream().map(Enum::name).toList()),
                CsvRecord.joinList(rescueSkills),
                CsvRecord.joinList(equipment.stream().map(Equipment::getName).toList()),
                status.name(), String.valueOf(maxSimultaneousIncidents));
    }

    public boolean hasSkill(String skill) {
        return rescueSkills.stream().anyMatch(s -> s.equalsIgnoreCase(skill));
    }

    public String getTeamId() {
        return teamId;
    }

    public List<String> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public List<AnimalType> getAnimalCategories() {
        return Collections.unmodifiableList(animalCategories);
    }

    public List<String> getRescueSkills() {
        return Collections.unmodifiableList(rescueSkills);
    }

    public List<Equipment> getEquipment() {
        return Collections.unmodifiableList(equipment);
    }

    public TeamStatus getStatus() {
        return status;
    }

    public void setStatus(TeamStatus status) {
        this.status = status;
    }

    public int getMaxSimultaneousIncidents() {
        return maxSimultaneousIncidents;
    }

    public int getCurrentWorkload() {
        return currentWorkload;
    }

    @Override
    public String toString() {
        return teamId + " | " + animalCategories + " | " + status
                + " | workload " + currentWorkload + "/" + maxSimultaneousIncidents;
    }
}

