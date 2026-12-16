package wildliferescue.service;

import java.util.*;
import java.util.concurrent.*;
import wildliferescue.exception.RescueSystemException;
import wildliferescue.model.*;

public class ConcurrentProcessor {
    private final IncidentManager manager;

    public ConcurrentProcessor(IncidentManager manager) {
        this.manager = manager;
    }

    public List<String> reportAll(List<RescueIncident> reports) {
        return run(reports, manager::reportIncident);
    }

    public List<String> assessAll(List<RescueIncident> incidents) {
        return run(incidents, i -> {
            manager.assessIncidentPriority(i.getIncidentId());
            return i.getIncidentId() + " " + i.getPriorityLevel();
        });
    }

    public List<String> searchAll(List<RescueIncident> incidents) {
        return run(incidents, i -> i.getIncidentId() + " -> " + manager
                .searchAvailableTeams(i.getIncidentId()).stream().map(RescueTeam::getTeamId).toList());
    }

    private interface Job {
        String run(RescueIncident incident) throws RescueSystemException;
    }

    private List<String> run(List<RescueIncident> items, Job job) {
        ExecutorService pool = Executors.newFixedThreadPool(4);
        try {
            List<Callable<String>> tasks = new ArrayList<>();
            for (RescueIncident item : items) {
                tasks.add(() -> job.run(item));
            }
            List<String> results = new ArrayList<>();
            for (Future<String> future : pool.invokeAll(tasks)) {
                try {
                    results.add(future.get());
                } catch (ExecutionException e) {
                    results.add("FAILED: " + e.getCause().getMessage());
                }
            }
            return results;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return List.of("Interrupted");
        } finally {
            pool.shutdown();
        }
    }
}
