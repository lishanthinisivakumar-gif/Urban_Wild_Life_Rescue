package wildliferescue.model;

public class PublicReporter extends Reporter {

    public PublicReporter(String name, String contactNumber) {
        super(name, contactNumber);
    }

    @Override
    public String getReporterType() {
        return "PUBLIC";
    }
}