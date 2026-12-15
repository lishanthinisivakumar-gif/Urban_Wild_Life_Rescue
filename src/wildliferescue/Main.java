package wildliferescue;

import java.util.List;
import wildliferescue.exception.RescueSystemException;
import wildliferescue.model.*;
import wildliferescue.service.IncidentManager;
import wildliferescue.service.PriorityCalculator;
import wildliferescue.service.TeamMatcher;

public class Main {

    public static void main(String[] args) {
        IncidentManager manager = new IncidentManager(new PriorityCalculator(), new TeamMatcher());
        RescueCoordinator coordinator = new RescueCoordinator("C-01", "Maya", manager);
        Reporter reporter = new StaffReporter("Sam Silva", "0719876543", "S-100");
        Equipment ladder = new Equipment("Ladder", "Rooftop access");
        Equipment net = new Equipment("Net", "Capture net");

        // Teams (T-02 can only take one incident at a time)
        RescueTeam t1 = new RescueTeam("T-01", List.of("Asha", "Ravi"),
                List.of(AnimalType.BIRD), List.of("climbing"), List.of(ladder),
                TeamStatus.AVAILABLE, 2);
        RescueTeam t2 = new RescueTeam("T-02", List.of("Nimal"),
                List.of(AnimalType.MAMMAL), List.of("capture"), List.of(),
                TeamStatus.AVAILABLE, 1);
        RescueTeam t3 = new RescueTeam("T-03", List.of("Kamal"),
                List.of(AnimalType.BIRD), List.of(), List.of(),
                TeamStatus.UNAVAILABLE, 1);
        for (RescueTeam t : List.of(t1, t2, t3)) {
            try {
                coordinator.registerTeam(t);
            } catch (RescueSystemException e) {
                System.out.println("Team rejected: " + e.getMessage());
            }
        }

        // Incidents
        String bird = report(manager, AnimalType.BIRD, AnimalCondition.INJURED, 2,
                "12 Main Street", true, reporter, List.of(ladder));
        String mammal1 = report(manager, AnimalType.MAMMAL, AnimalCondition.TRAPPED, 1,
                "Garden Lane", false, reporter, List.of());
        String mammal2 = report(manager, AnimalType.MAMMAL, AnimalCondition.INJURED, 1,
                "Highway 5", false, reporter, List.of());
        String needsNet = report(manager, AnimalType.BIRD, AnimalCondition.TRAPPED, 1,
                "Park Avenue", false, reporter, List.of(net));

        System.out.println("--- Assigning teams ---");
        assign(coordinator, bird, "T-01");        // OK
        assign(coordinator, mammal1, "T-02");     // OK (T-02 is now full)
        assign(coordinator, mammal2, "T-02");     // team not available
        assign(coordinator, bird, "T-02");        // already assigned
        assign(coordinator, needsNet, "T-01");    // missing equipment (net)
        assign(coordinator, needsNet, "T-03");    // team unavailable
        assign(coordinator, "INC-999", "T-01");   // incident not found
        assign(coordinator, mammal2, "T-99");     // team not found

        System.out.println("--- Pending assignment ---");
        try {
            List<RescueTeam> found = coordinator.searchTeams(mammal2);
            System.out.println(mammal2 + " suitable teams: " + found.size());
        } catch (RescueSystemException e) {
            System.out.println("Search failed: " + e.getMessage());
        }
        System.out.println("Pending incidents: " + manager.getPendingIncidents());

        System.out.println("--- Updating status ---");
        update(manager, mammal2, IncidentStatus.COMPLETED);        // no team assigned
        update(manager, mammal1, IncidentStatus.IN_PROGRESS);
        update(manager, mammal1, IncidentStatus.COMPLETED);
        System.out.println(t2);                                    // back to AVAILABLE, workload 0/1
        System.out.println("Completed incidents: " + manager.getCompletedIncidents());

        System.out.println("--- Handled by coordinator " + coordinator.getName() + " ---");
        for (RescueIncident i : coordinator.getHandledIncidents()) {
            System.out.println(i);
        }
    }

    private static String report(IncidentManager manager, AnimalType type,
                                 AnimalCondition condition, int count, String location,
                                 boolean danger, Reporter reporter, List<Equipment> equipment) {
        try {
            return manager.reportIncident(new RescueIncident(null,
                    new Animal(type, condition, count), location, danger, reporter, equipment));
        } catch (RescueSystemException e) {
            System.out.println("Incident rejected: " + e.getMessage());
            return null;
        }
    }

    private static void assign(RescueCoordinator coordinator, String incidentId, String teamId) {
        try {
            coordinator.assignTeam(incidentId, teamId);
            System.out.println("Assigned " + teamId + " to " + incidentId);
        } catch (RescueSystemException e) {
            System.out.println("Cannot assign " + teamId + " to " + incidentId + ": " + e.getMessage());
        }
    }

    private static void update(IncidentManager manager, String incidentId, IncidentStatus status) {
        try {
            manager.updateIncidentStatus(incidentId, status);
            System.out.println(incidentId + " is now " + status);
        } catch (RescueSystemException e) {
            System.out.println("Cannot update " + incidentId + ": " + e.getMessage());
        }
    }
}