package exception;

public class SaveStateCorruptedException extends ShooterException {
    public SaveStateCorruptedException(String message, Throwable cause) {
        super(message, cause);
    }
}