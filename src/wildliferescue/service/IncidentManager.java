package wildliferescue.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import wildliferescue.exception.*;
import wildliferescue.model.RescueIncident;

/** Central class that manages incidents. */
public class IncidentManager {
    private final List<RescueIncident> incidents = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);

    /**
     * Use case: Report Incident.
     * Validates the details, generates an ID if needed, stores the incident.
     * @return the incident ID
     */
    public synchronized String reportIncident(RescueIncident incident)
            throws RescueSystemException {
        validateIncident(incident);
        if (incident.getIncidentId() == null || incident.getIncidentId().isBlank()) {
            incident.setIncidentId(generateIncidentId());
        }
        incidents.add(incident);
        return incident.getIncidentId();
    }

    /** Use case: Validate Incident Details. */
    public void validateIncident(RescueIncident incident)
            throws InvalidAnimalTypeException, MissingLocationException,
                   InvalidIncidentException, DuplicateIncidentException {
        if (incident == null) {
            throw new InvalidIncidentException("Incident details are missing.");
        }
        if (incident.getAnimal() == null || !incident.getAnimal().isValidType()) {
            throw new InvalidAnimalTypeException("Animal type is missing or invalid.");
        }
        if (incident.getAnimal().getCondition() == null) {
            throw new InvalidIncidentException("Animal condition is required.");
        }
        if (incident.getAnimal().getNumberOfAnimals() <= 0) {
            throw new InvalidIncidentException("Number of animals must be greater than 0.");
        }
        if (incident.getLocation() == null || incident.getLocation().isBlank()) {
            throw new MissingLocationException("Location is required.");
        }
        if (incident.getReporter() == null
                || incident.getReporter().getContactNumber() == null
                || incident.getReporter().getContactNumber().isBlank()) {
            throw new InvalidIncidentException("Reporter contact details are required.");
        }
        String id = incident.getIncidentId();
        if (id != null && !id.isBlank() && findIncidentById(id) != null) {
            throw new DuplicateIncidentException("Incident ID already exists: " + id);
        }
    }

    /** Generates a unique ID such as INC-001. */
    public String generateIncidentId() {
        String id;
        do {
            id = String.format("INC-%03d", idCounter.getAndIncrement());
        } while (findIncidentById(id) != null);
        return id;
    }

    /** @return the incident, or null if there is no incident with that ID */
    public RescueIncident findIncidentById(String incidentId) {
        for (RescueIncident incident : incidents) {
            if (incident.getIncidentId().equalsIgnoreCase(incidentId)) {
                return incident;
            }
        }
        return null;
    }

    public List<RescueIncident> getIncidents() {
        return Collections.unmodifiableList(incidents);
    }
}