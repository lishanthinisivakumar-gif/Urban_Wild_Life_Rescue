package wildliferescue.model;

/** Abstract parent of everyone who can report an incident. */
public abstract class Reporter {
    private final String name;
    private final String contactNumber;

    protected Reporter(String name, String contactNumber) {
        this.name = name;
        this.contactNumber = contactNumber;
    }

    public String getName() {
        return name;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    /** Each subclass says what kind of reporter it is. */
    public abstract String getReporterType();
}