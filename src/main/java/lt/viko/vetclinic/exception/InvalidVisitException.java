package lt.viko.vetclinic.exception;

/** Thrown when a visit breaks scheduling rules (past date, vet busy, missing diagnosis...). */
public class InvalidVisitException extends ClinicException {
    public InvalidVisitException(String message) {
        super(message);
    }
}
