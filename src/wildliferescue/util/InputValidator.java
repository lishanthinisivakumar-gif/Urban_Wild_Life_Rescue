package wildliferescue.util;

import wildliferescue.exception.InvalidAnimalTypeException;
import wildliferescue.exception.InvalidIncidentException;
import wildliferescue.exception.MissingLocationException;
import wildliferescue.model.AnimalCondition;
import wildliferescue.model.AnimalType;

/** Checks and converts raw text input (for example typed by a user). */
public final class InputValidator {

    private InputValidator() {
    }

    public static AnimalType parseAnimalType(String text) throws InvalidAnimalTypeException {
        if (text == null || text.isBlank()) {
            throw new InvalidAnimalTypeException("Animal type is required.");
        }
        try {
            return AnimalType.valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidAnimalTypeException(
                    "Unknown animal type '" + text + "'. Use BIRD, REPTILE or MAMMAL.");
        }
    }

    public static AnimalCondition parseCondition(String text) throws InvalidIncidentException {
        if (text == null || text.isBlank()) {
            throw new InvalidIncidentException("Condition is required.");
        }
        try {
            return AnimalCondition.valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidIncidentException("Unknown condition '" + text
                    + "'. Use INJURED, TRAPPED, DISPLACED or ABANDONED.");
        }
    }

    public static int parsePositiveInt(String text, String fieldName)
            throws InvalidIncidentException {
        try {
            int value = Integer.parseInt(text.trim());
            if (value <= 0) {
                throw new InvalidIncidentException(fieldName + " must be greater than 0.");
            }
            return value;
        } catch (NumberFormatException | NullPointerException e) {
            throw new InvalidIncidentException(fieldName + " must be a whole number.");
        }
    }

    public static boolean parseYesNo(String text) throws InvalidIncidentException {
        if (text != null) {
            String t = text.trim().toLowerCase();
            if (t.equals("yes") || t.equals("y")) {
                return true;
            }
            if (t.equals("no") || t.equals("n")) {
                return false;
            }
        }
        throw new InvalidIncidentException("Please answer Yes or No.");
    }

    public static String requireLocation(String text) throws MissingLocationException {
        if (text == null || text.isBlank()) {
            throw new MissingLocationException("Location is required.");
        }
        return text.trim();
    }

    public static String requireText(String text, String fieldName)
            throws InvalidIncidentException {
        if (text == null || text.isBlank()) {
            throw new InvalidIncidentException(fieldName + " is required.");
        }
        return text.trim();
    }
}