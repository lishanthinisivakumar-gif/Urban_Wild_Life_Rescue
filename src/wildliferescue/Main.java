package wildliferescue;

import java.nio.file.Path;
import java.util.*;
import wildliferescue.exception.*;
import wildliferescue.model.*;
import wildliferescue.service.*;
import wildliferescue.util.InputValidator;

public class Main {
    private static final Scanner IN = new Scanner(System.in);

    public static void main(String[] args) {
        IncidentManager manager = new IncidentManager(new PriorityCalculator(), new TeamMatcher());
        RescueCoordinator coordinator = new RescueCoordinator("C-01", "Maya", manager);
        Path dir = Path.of(args.length > 0 ? args[0] : "data");
        FileManager files = new FileManager(dir);
        try {
            files.load(manager).forEach(e -> System.out.println("Skipped " + e));
        } catch (FileHandlingException e) {
            System.out.println(e.getMessage());
        }
        while (true) {
            System.out.println("\n1 Report  2 View  3 Assess priority  4 Register team  5 Search teams"
                    + "\n6 Assign  7 Update status  8 Rescue report  9 Process pending concurrently  0 Exit");
            try {
                switch (ask("Choice")) {
                    case "1" -> {
                        System.out.println("Reported " + manager.reportIncident(readIncident()));
                        files.save(manager);
                    }
                    case "2" -> manager.getIncidentsByPriority().forEach(i -> System.out.println(
                            i + " | " + i.getPriorityLevel() + " (" + i.getPriorityScore() + ")"
                            + (i.getAssignedTeam() == null ? "" : " | " + i.getAssignedTeam().getTeamId())));
                    case "3" -> {
                        String id = ask("Incident ID");
                        coordinator.assessIncidentPriority(id);
                        System.out.println(manager.findIncidentById(id).getPriorityLevel());
                    }
                    case "4" -> {
                        coordinator.registerTeam(readTeam());
                        files.save(manager);
                        System.out.println("Team registered");
                    }
                    case "5" -> {
                        List<RescueTeam> found = coordinator.searchTeams(ask("Incident ID"));
                        files.save(manager);
                        if (found.isEmpty()) {
                            System.out.println("No suitable team. Incident is Pending Assignment.");
                        }
                        found.forEach(System.out::println);
                    }
                    case "6" -> {
                        coordinator.assignTeam(ask("Incident ID"), ask("Team ID"));
                        files.save(manager);
                        System.out.println("Assigned");
                    }
                    case "7" -> {
                        String id = ask("Incident ID");
                        String status = ask("IN_PROGRESS or COMPLETED").toUpperCase();
                        manager.updateIncidentStatus(id, IncidentStatus.valueOf(status));
                        files.save(manager);
                        System.out.println("Updated");
                    }
                    case "8" -> {
                        files.writeReport(manager, dir.resolve("report.txt"));
                        System.out.println("Written to " + dir.resolve("report.txt"));
                    }
                    case "9" -> {
                        List<RescueIncident> open = manager.getIncidents().stream()
                                .filter(i -> i.getAssignedTeam() == null).toList();
                        ConcurrentProcessor processor = new ConcurrentProcessor(manager);
                        processor.assessAll(open).forEach(System.out::println);
                        processor.searchAll(open).forEach(System.out::println);
                        files.save(manager);
                    }
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Unknown choice");
                }
            } catch (RescueSystemException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Error: invalid value");
            } catch (NoSuchElementException e) {
                return;
            }
        }
    }

    private static String ask(String prompt) {
        System.out.print(prompt + ": ");
        return IN.nextLine().trim();
    }

    private static List<String> askList(String prompt) {
        return Arrays.stream(ask(prompt + " (separate with ;)").split(";"))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    private static RescueIncident readIncident() throws RescueSystemException {
        AnimalType type = InputValidator.parseAnimalType(ask("Animal (BIRD/REPTILE/MAMMAL)"));
        AnimalCondition condition = InputValidator.parseCondition(ask("Condition"));
        String location = InputValidator.requireLocation(ask("Location"));
        int count = InputValidator.parsePositiveInt(ask("Number of animals"), "Number of animals");
        boolean danger = InputValidator.parseYesNo(ask("Immediate danger (Yes/No)"));
        List<Equipment> equipment = askList("Equipment needed").stream()
                .map(n -> new Equipment(n, n)).toList();
        List<String> skills = askList("Skills needed");
        String name = InputValidator.requireText(ask("Reporter name"), "Name");
        String contact = InputValidator.requireText(ask("Contact number"), "Contact number");
        String staffId = ask("Staff ID (blank if public)");
        Reporter reporter = staffId.isEmpty()
                ? new PublicReporter(name, contact) : new StaffReporter(name, contact, staffId);
        RescueIncident incident = new RescueIncident(null, new Animal(type, condition, count),
                location, danger, reporter, equipment);
        skills.forEach(incident::addRequiredSkill);
        return incident;
    }

    private static RescueTeam readTeam() throws RescueSystemException {
        String id = ask("Team ID");
        List<String> members = askList("Members");
        List<AnimalType> types = new ArrayList<>();
        for (String t : askList("Animal categories")) {
            types.add(InputValidator.parseAnimalType(t));
        }
        List<String> skills = askList("Skills");
        List<Equipment> equipment = askList("Equipment").stream().map(n -> new Equipment(n, n)).toList();
        int max = InputValidator.parsePositiveInt(ask("Max simultaneous incidents"), "Maximum");
        return new RescueTeam(id, members, types, skills, equipment, TeamStatus.AVAILABLE, max);
    }
}
