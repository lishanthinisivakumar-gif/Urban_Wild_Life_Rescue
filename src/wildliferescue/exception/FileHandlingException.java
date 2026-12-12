package wildliferescue.exception;

public class FileHandlingException extends RescueSystemException {

    public FileHandlingException(String message) {
        super(message);
    }

    public FileHandlingException(String message, Throwable cause) {
        super(message, cause);
    }
}