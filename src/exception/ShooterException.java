package exception;

public class ShooterException extends Exception {
    public ShooterException(String message) {
        super(message);
    }

    public ShooterException(String message, Throwable cause) {
        super(message, cause);
    }
}