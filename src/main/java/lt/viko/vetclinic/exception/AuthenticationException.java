package lt.viko.vetclinic.exception;

/** Thrown when the user name or password is wrong. */
public class AuthenticationException extends ClinicException {
    public AuthenticationException(String message) {
        super(message);
    }
}
