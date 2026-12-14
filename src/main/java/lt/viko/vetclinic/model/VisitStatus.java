package lt.viko.vetclinic.model;

public enum VisitStatus {
    SCHEDULED("Scheduled"), COMPLETED("Completed"), CANCELLED("Cancelled");

    private final String label;

    VisitStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
