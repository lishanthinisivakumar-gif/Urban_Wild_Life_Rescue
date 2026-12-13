package wildliferescue.service;

import wildliferescue.exception.InvalidPriorityException;
import wildliferescue.model.AnimalCondition;
import wildliferescue.model.PriorityLevel;
import wildliferescue.model.RescueIncident;

/**
 * Calculates a priority score and level for an incident (brief, section 3).
 * Score = condition points + immediate danger points + number of animals + location risk.
 */
public class PriorityCalculator {
    private static final int DANGER_POINTS = 30;
    private static final int POINTS_PER_ANIMAL = 4;
    private static final int MAX_ANIMALS_COUNTED = 5;
    private static final int LOCATION_RISK_POINTS = 10;

    private static final String[] RISKY_LOCATION_WORDS =
            {"road", "highway", "railway", "river", "rooftop", "roof", "bridge", "junction"};

    public int calculateScore(RescueIncident incident) throws InvalidPriorityException {
        if (incident == null || incident.getAnimal() == null
                || incident.getAnimal().getCondition() == null) {
            throw new InvalidPriorityException("Priority information is missing or invalid.");
        }
        if (incident.getLocation() == null || incident.getLocation().isBlank()) {
            throw new InvalidPriorityException("Cannot assess priority without a location.");
        }
        int count = incident.getAnimal().getNumberOfAnimals();
        if (count <= 0) {
            throw new InvalidPriorityException("Number of animals must be greater than 0.");
        }

        int score = conditionPoints(incident.getAnimal().getCondition());
        if (incident.isImmediateDanger()) {
            score += DANGER_POINTS;
        }
        score += Math.min(count, MAX_ANIMALS_COUNTED) * POINTS_PER_ANIMAL;
        score += locationRiskPoints(incident.getLocation());
        return score;
    }

    public PriorityLevel categorise(int score) {
        if (score >= 75) {
            return PriorityLevel.CRITICAL;
        }
        if (score >= 50) {
            return PriorityLevel.HIGH;
        }
        if (score >= 25) {
            return PriorityLevel.MEDIUM;
        }
        return PriorityLevel.LOW;
    }

    /** Calculates the score and level, then stores them on the incident. */
    public void assignPriority(RescueIncident incident) throws InvalidPriorityException {
        int score = calculateScore(incident);
        incident.setPriority(score, categorise(score));
    }

    private int conditionPoints(AnimalCondition condition) {
        switch (condition) {
            case INJURED:
                return 40;
            case TRAPPED:
                return 30;
            case ABANDONED:
                return 20;
            case DISPLACED:
                return 15;
            default:
                return 0;
        }
    }

    private int locationRiskPoints(String location) {
        String text = location.toLowerCase();
        for (String word : RISKY_LOCATION_WORDS) {
            if (text.contains(word)) {
                return LOCATION_RISK_POINTS;
            }
        }
        return 0;
    }
}