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
        Reporter reporter = new PublicReporter("Alex Perera", "0771234567");
        Equipment ladder = new Equipment("Ladder", "Rooftop access");
        Equipment net = new Equipment("Net", "Capture net");

        System.out.println("--- Registering teams ---");
        register(manager, new RescueTeam("T-01", List.of("Asha", "Ravi"),
                List.of(AnimalType.BIRD), List.of("climbing"), List.of(ladder),
                TeamStatus.AVAILABLE, 2));
        register(manager, new RescueTeam("T-02", List.of("Nimal"),
                List.of(AnimalType.MAMMAL, AnimalType.REPTILE), List.of("capture"), List.of(),
                TeamStatus.AVAILABLE, 1));
        register(manager, new RescueTeam("T-01", List.of("Kamal"),
                List.of(AnimalType.BIRD), List.of(), List.of(),
                TeamStatus.AVAILABLE, 1));                       // duplicate ID
        register(manager, new RescueTeam("T-03", List.of(),
                List.of(AnimalType.BIRD), List.of(), List.of(),
                TeamStatus.AVAILABLE, 1));                       // no members

        System.out.println("--- Reporting incidents ---");
        String birdId = report(manager, AnimalType.BIRD, AnimalCondition.INJURED, 2,
                "12 Main Street", true, reporter, List.of(ladder));
        String reptileId = report(manager, AnimalType.REPTILE, AnimalCondition.TRAPPED, 1,
                "Garden Lane", false, reporter, List.of());
        String needsNetId = report(manager, AnimalType.BIRD, AnimalCondition.TRAPPED, 1,
                "Park Avenue", false, reporter, List.of(net));   // nobody has a net

        System.out.println("--- Searching for teams ---");
        search(manager, birdId);
        search(manager, reptileId);
        search(manager, needsNetId);
        search(manager, "INC-999");

        System.out.println("--- Status after searching ---");
        for (RescueIncident i : manager.getIncidents()) {
            System.out.println(i);
        }
    }

    private static void register(IncidentManager manager, RescueTeam team) {
        try {
            manager.registerTeam(team);
            System.out.println("Registered: " + team);
        } catch (RescueSystemException e) {
            System.out.println("Rejected team: " + e.getMessage());
        }
    }

    private static String report(IncidentManager manager, AnimalType type,
                                 AnimalCondition condition, int count, String location,
                                 boolean danger, Reporter reporter, List<Equipment> equipment) {
        try {
            RescueIncident incident = new RescueIncident(null,
                    new Animal(type, condition, count), location, danger, reporter, equipment);
            String id = manager.reportIncident(incident);
            System.out.println("Reported OK: " + id);
            return id;
        } catch (RescueSystemException e) {
            System.out.println("Rejected incident: " + e.getMessage());
            return null;
        }
    }

    private static void search(IncidentManager manager, String incidentId) {
        try {
            List<RescueTeam> found = manager.searchAvailableTeams(incidentId);
            System.out.println(incidentId + " -> " + (found.isEmpty() ? "no suitable team" : found));
        } catch (RescueSystemException e) {
            System.out.println("Search failed: " + e.getMessage());
        }
    }
}