package wildliferescue.exception;

/** Base class for all checked exceptions in the system. */
public class RescueSystemException extends Exception {

    public RescueSystemException(String message) {
        super(message);
    }

    public RescueSystemException(String message, Throwable cause) {
        super(message, cause);
    }
}