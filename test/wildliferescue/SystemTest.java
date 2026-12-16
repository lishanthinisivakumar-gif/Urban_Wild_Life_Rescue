package wildliferescue;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import java.util.*;
import java.util.stream.IntStream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import wildliferescue.exception.*;
import wildliferescue.model.*;
import wildliferescue.service.*;

class SystemTest {
    private IncidentManager manager;

    @BeforeEach
    void setUp() throws Exception {
        manager = new IncidentManager(new PriorityCalculator(), new TeamMatcher());
        manager.registerTeam(team("T-01", 1));
    }

    private RescueTeam team(String id, int max) {
        return new RescueTeam(id, List.of("A"), List.of(AnimalType.BIRD), List.of("climbing"),
                List.of(new Equipment("Ladder", "")), TeamStatus.AVAILABLE, max);
    }

    private RescueIncident incident(String id, String location, String... equipment) {
        return new RescueIncident(id, new Animal(AnimalType.BIRD, AnimalCondition.INJURED, 2),
                location, true, new PublicReporter("Sam", "071"),
                Arrays.stream(equipment).map(n -> new Equipment(n, n)).toList());
    }

    @Test
    void priorityScoreAndLevel() throws Exception {
        String id = manager.reportIncident(incident(null, "Main Road"));
        assertEquals(88, manager.findIncidentById(id).getPriorityScore());
        assertEquals(PriorityLevel.CRITICAL, manager.findIncidentById(id).getPriorityLevel());
    }

    @Test
    void categoryBoundaries() {
        PriorityCalculator c = new PriorityCalculator();
        assertEquals(PriorityLevel.LOW, c.categorise(24));
        assertEquals(PriorityLevel.MEDIUM, c.categorise(25));
        assertEquals(PriorityLevel.HIGH, c.categorise(50));
        assertEquals(PriorityLevel.CRITICAL, c.categorise(75));
    }

    @Test
    void rejectsBadReports() throws Exception {
        assertThrows(MissingLocationException.class, () -> manager.reportIncident(incident(null, " ")));
        manager.reportIncident(incident("X-1", "Park"));
        assertThrows(DuplicateIncidentException.class,
                () -> manager.reportIncident(incident("X-1", "Park")));
    }

    @Test
    void assignmentRules() throws Exception {
        String needsNet = manager.reportIncident(incident(null, "Park", "Net"));
        assertThrows(MissingEquipmentException.class, () -> manager.assignTeam(needsNet, "T-01"));
        assertTrue(manager.searchAvailableTeams(needsNet).isEmpty());
        assertEquals(1, manager.getPendingIncidents().size());
        String first = manager.reportIncident(incident(null, "Park"));
        String second = manager.reportIncident(incident(null, "Park"));
        manager.assignTeam(first, "T-01");
        assertThrows(TeamUnavailableException.class, () -> manager.assignTeam(second, "T-01"));
    }

    @Test
    void statusFlowReleasesTeamOnce() throws Exception {
        String id = manager.reportIncident(incident(null, "Park"));
        manager.assignTeam(id, "T-01");
        assertThrows(InvalidIncidentException.class,
                () -> manager.updateIncidentStatus(id, IncidentStatus.COMPLETED));
        manager.updateIncidentStatus(id, IncidentStatus.IN_PROGRESS);
        manager.updateIncidentStatus(id, IncidentStatus.COMPLETED);
        assertThrows(InvalidIncidentException.class,
                () -> manager.updateIncidentStatus(id, IncidentStatus.COMPLETED));
        assertEquals(0, manager.findTeamById("T-01").getCurrentWorkload());
        assertTrue(manager.findTeamById("T-01").isAvailable());
    }

    @Test
    void concurrentReportsHaveUniqueIds() {
        List<RescueIncident> reports = IntStream.range(0, 200)
                .mapToObj(i -> incident(null, "Park")).toList();
        List<String> ids = new ConcurrentProcessor(manager).reportAll(reports);
        assertEquals(200, new HashSet<>(ids).size());
        assertEquals(200, manager.getIncidents().size());
    }

    @Test
    void saveAndLoadKeepsData(@TempDir Path dir) throws Exception {
        String id = manager.reportIncident(incident(null, "Park, gate 2", "Ladder"));
        manager.assignTeam(id, "T-01");
        new FileManager(dir).save(manager);
        IncidentManager loaded = new IncidentManager(new PriorityCalculator(), new TeamMatcher());
        assertTrue(new FileManager(dir).load(loaded).isEmpty());
        assertEquals("T-01", loaded.findIncidentById(id).getAssignedTeam().getTeamId());
        assertEquals(1, loaded.findTeamById("T-01").getCurrentWorkload());
        List<String> before = Files.readAllLines(dir.resolve("incidents.csv"));
        new FileManager(dir).save(loaded);
        assertEquals(before, Files.readAllLines(dir.resolve("incidents.csv")));
    }

    @Test
    void invalidRowsAreSkipped() throws Exception {
        List<String> errors = new FileManager(Path.of("data/invalid")).load(manager);
        assertEquals(5, errors.size());
        assertEquals(1, manager.getIncidents().size());
    }

    @Test
    void writeFailureIsReported(@TempDir Path dir) throws Exception {
        Path blocker = Files.createFile(dir.resolve("file"));
        assertThrows(FileHandlingException.class, () -> new FileManager(blocker).save(manager));
    }
}
