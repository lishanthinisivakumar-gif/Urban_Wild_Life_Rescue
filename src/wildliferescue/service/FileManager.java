package wildliferescue.service;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import wildliferescue.exception.*;
import wildliferescue.model.*;
import wildliferescue.util.InputValidator;

/** Loads and saves CSV files. Bad rows are skipped and returned as messages. */
public class FileManager {
    private final Path teamFile;
    private final Path incidentFile;

    public FileManager(Path dataDir) {
        teamFile = dataDir.resolve("teams.csv");
        incidentFile = dataDir.resolve("incidents.csv");
    }

    private interface RowHandler {
        void accept(String[] f) throws RescueSystemException;
    }

    public List<String> load(IncidentManager manager) throws FileHandlingException {
        List<String> errors = new ArrayList<>();
        read(teamFile, 7, errors, f -> manager.registerTeam(new RescueTeam(f[0], list(f[1]),
                list(f[2]).stream().map(AnimalType::valueOf).toList(), list(f[3]),
                equipment(f[4]), TeamStatus.valueOf(f[5]), Integer.parseInt(f[6]))));
        read(incidentFile, 15, errors, f -> {
            Reporter reporter = f[6].equals("STAFF")
                    ? new StaffReporter(f[7], f[8], f[9]) : new PublicReporter(f[7], f[8]);
            RescueIncident incident = new RescueIncident(f[0],
                    new Animal(InputValidator.parseAnimalType(f[1]), InputValidator.parseCondition(f[2]),
                            InputValidator.parsePositiveInt(f[3], "Number of animals")),
                    f[4], InputValidator.parseYesNo(f[5]), reporter, equipment(f[10]));
            list(f[11]).forEach(incident::addRequiredSkill);
            incident.setReportedTime(LocalDateTime.parse(f[14]));
            manager.restoreIncident(incident, f[13], IncidentStatus.valueOf(f[12]));
        });
        return errors;
    }

    private void read(Path file, int columns, List<String> errors, RowHandler handler)
            throws FileHandlingException {
        if (!Files.exists(file)) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(file);
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).isBlank() || lines.get(i).startsWith("#")) {
                    continue;
                }
                try {
                    String[] f = lines.get(i).split(",", -1);
                    if (f.length != columns) {
                        throw new InvalidCsvDataException("expected " + columns + " columns");
                    }
                    handler.accept(f);
                } catch (RescueSystemException | RuntimeException e) {
                    errors.add(file.getFileName() + " line " + (i + 1) + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new FileHandlingException("Could not read " + file, e);
        }
    }

    public void save(IncidentManager manager) throws FileHandlingException {
        write(teamFile, manager.getTeams());
        write(incidentFile, manager.getIncidents());
    }

    private void write(Path file, List<? extends CsvRecord> records) throws FileHandlingException {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(temp, records.stream().map(CsvRecord::toCsvLine).toList());
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FileHandlingException("Could not write " + file, e);
        }
    }

    public void writeReport(IncidentManager manager, Path report) throws FileHandlingException {
        List<String> out = new ArrayList<>();
        out.add("RESCUE REPORT " + LocalDateTime.now());
        section(out, "Completed", manager.getCompletedIncidents());
        section(out, "Pending assignment", manager.getPendingIncidents());
        try {
            Files.write(report, out);
        } catch (IOException e) {
            throw new FileHandlingException("Could not write " + report, e);
        }
    }

    private void section(List<String> out, String title, List<RescueIncident> items) {
        out.add("");
        out.add(title + " (" + items.size() + ")");
        items.forEach(i -> out.add(i + " | " + i.getPriorityLevel()));
    }

    private static List<String> list(String text) {
        return text.isBlank() ? List.of() : List.of(text.split(";"));
    }

    private static List<Equipment> equipment(String text) {
        return list(text).stream().map(n -> new Equipment(n, n)).toList();
    }
}
