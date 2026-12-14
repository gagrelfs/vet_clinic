package lt.viko.vetclinic.exception;

/** Technical error while working with the database; wraps {@link java.sql.SQLException}. */
public class DataAccessException extends ClinicException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
