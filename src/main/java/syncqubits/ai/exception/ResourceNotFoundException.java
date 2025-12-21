package syncqubits.ai.exception;

public class ResourceNotFoundException extends TestimonialException {
    public ResourceNotFoundException(String message) {
        super(message, "RESOURCE_NOT_FOUND");
    }

    public ResourceNotFoundException(String resourceName, String identifier) {
        super(String.format("%s not found with identifier: %s", resourceName, identifier), "RESOURCE_NOT_FOUND");
    }
}

