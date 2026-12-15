package wildliferescue.model;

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

    public abstract String getReporterType();
}