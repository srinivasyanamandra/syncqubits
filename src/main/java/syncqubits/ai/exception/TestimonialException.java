package syncqubits.ai.exception;

public class TestimonialException extends RuntimeException {
    private String errorCode;

    public TestimonialException(String message) {
        super(message);
        this.errorCode = "TESTIMONIAL_ERROR";
    }

    public TestimonialException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public TestimonialException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "TESTIMONIAL_ERROR";
    }

    public TestimonialException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}

