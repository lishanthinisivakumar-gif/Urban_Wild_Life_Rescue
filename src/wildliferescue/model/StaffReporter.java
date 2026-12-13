package wildliferescue.model;

public class StaffReporter extends Reporter {
    private final String staffId;

    public StaffReporter(String name, String contactNumber, String staffId) {
        super(name, contactNumber);
        this.staffId = staffId;
    }

    public String getStaffId() {
        return staffId;
    }

    @Override
    public String getReporterType() {
        return "STAFF";
    }
}
