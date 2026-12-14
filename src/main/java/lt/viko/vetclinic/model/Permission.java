package lt.viko.vetclinic.model;

/** Single operation that a role may or may not perform. */
public enum Permission {
    MANAGE_OWNERS, MANAGE_ANIMALS, MANAGE_VISITS, MANAGE_VACCINATIONS, DELETE_RECORDS, VIEW_REPORTS
}
