package lt.viko.vetclinic.model;

public enum Species {
    DOG("Dog"), CAT("Cat"), BIRD("Bird");

    private final String label;

    Species(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
