package syncqubits.ai.exception;

public class OperationNotAllowedException extends TestimonialException {
    public OperationNotAllowedException(String message) {
        super(message, "OPERATION_NOT_ALLOWED");
    }

    public OperationNotAllowedException(String message, Throwable cause) {
        super(message, "OPERATION_NOT_ALLOWED", cause);
    }
}

