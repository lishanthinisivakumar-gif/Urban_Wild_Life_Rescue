package wildliferescue;

import java.util.List;
import wildliferescue.exception.RescueSystemException;
import wildliferescue.model.*;
import wildliferescue.service.IncidentManager;
import wildliferescue.service.PriorityCalculator;

public class Main {

    public static void main(String[] args) {
        IncidentManager manager = new IncidentManager(new PriorityCalculator());
        Reporter reporter = new PublicReporter("Alex Perera", "0771234567");

        System.out.println("--- Reporting four incidents ---");
        report(manager, AnimalType.BIRD, AnimalCondition.INJURED, 2, "12 Main Street", true, reporter);
        report(manager, AnimalType.REPTILE, AnimalCondition.DISPLACED, 1, "Garden Lane", false, reporter);
        report(manager, AnimalType.MAMMAL, AnimalCondition.INJURED, 1, "Highway 5", false, reporter);
        report(manager, AnimalType.BIRD, AnimalCondition.ABANDONED, 3, "Park Avenue", false, reporter);

        System.out.println("--- Incidents sorted by priority (Critical first) ---");
        for (RescueIncident i : manager.getIncidentsByPriority()) {
            System.out.println(i.getPriorityLevel() + " (" + i.getPriorityScore() + ") | " + i);
        }

        System.out.println("--- Re-assessing an incident that does not exist ---");
        try {
            manager.assessIncidentPriority("INC-999");
        } catch (RescueSystemException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }

    private static void report(IncidentManager manager, AnimalType type,
                               AnimalCondition condition, int count, String location,
                               boolean danger, Reporter reporter) {
        try {
            RescueIncident incident = new RescueIncident(null,
                    new Animal(type, condition, count), location, danger, reporter, List.of());
            System.out.println("Reported OK: " + manager.reportIncident(incident));
        } catch (RescueSystemException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}