package syncqubits.ai.exception;

public class InvalidRequestException extends TestimonialException {
    public InvalidRequestException(String message) {
        super(message, "INVALID_REQUEST");
    }

    public InvalidRequestException(String message, Throwable cause) {
        super(message, "INVALID_REQUEST", cause);
    }
}

