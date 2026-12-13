package wildliferescue;

import java.util.List;
import wildliferescue.model.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Urban Wildlife Rescue Coordination System: Day 1 check ===");

        // Reporters: inheritance + polymorphism
        List<Reporter> reporters = List.of(
                new PublicReporter("Alex Perera", "0771234567"),
                new StaffReporter("Sam Silva", "0719876543", "S-100"));
        for (Reporter r : reporters) {
            System.out.println(r.getName() + " is a " + r.getReporterType() + " reporter");
        }

        // Entities
        Equipment ladder = new Equipment("Ladder", "Rooftop access");
        Animal animal = new Animal(AnimalType.BIRD, AnimalCondition.INJURED, 2);
        RescueIncident incident = new RescueIncident("INC-001", animal,
                "12 Main Street", true, reporters.get(0), List.of(ladder));
        RescueTeam team = new RescueTeam("T-01", List.of("Asha", "Ravi"),
                List.of(AnimalType.BIRD), List.of("climbing"),
                List.of(ladder), TeamStatus.AVAILABLE, 2);

        System.out.println(incident);
        System.out.println(team);
        System.out.println("Team can handle birds? " + team.canHandle(animal.getAnimalType()));
        System.out.println("Team has ladder?       " + team.hasEquipment(ladder));
        System.out.println("Team available?        " + team.isAvailable());

        // Assign and complete
        incident.assignTeam(team);
        team.increaseWorkload();
        System.out.println("After assigning: " + incident + " | " + team);
        team.updateStatus(incident, IncidentStatus.COMPLETED);
        System.out.println("After completing: " + incident + " | " + team);
    }
}