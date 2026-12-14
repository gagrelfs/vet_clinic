package lt.viko.vetclinic.exception;

/** Thrown when the signed-in user's role does not allow the requested operation. */
public class AccessDeniedException extends ClinicException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
