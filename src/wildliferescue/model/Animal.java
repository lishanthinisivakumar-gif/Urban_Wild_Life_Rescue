package wildliferescue.model;

public class Animal {
    private final AnimalType animalType;
    private final AnimalCondition condition;
    private final int numberOfAnimals;

    public Animal(AnimalType animalType, AnimalCondition condition, int numberOfAnimals) {
        this.animalType = animalType;
        this.condition = condition;
        this.numberOfAnimals = numberOfAnimals;
    }

    public AnimalType getAnimalType() {
        return animalType;
    }

    public AnimalCondition getCondition() {
        return condition;
    }

    public int getNumberOfAnimals() {
        return numberOfAnimals;
    }

    /** True if an animal type has been set. More checks are added on Day 2. */
    public boolean isValidType() {
        return animalType != null;
    }

    @Override
    public String toString() {
        return numberOfAnimals + " x " + animalType + " (" + condition + ")";
    }
}