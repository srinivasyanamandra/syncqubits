package syncqubits.ai.utility;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import syncqubits.ai.exception.InvalidRequestException;

import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Utility component containing business logic and validation utilities
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ValidationUtility {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}$");
    private static final Pattern URL_PATTERN = Pattern.compile("^(https?://)?([\\da-z\\.-]+)\\.([a-z\\.]{2,6})(/[/\\w \\.-]*)*/?$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+]?[0-9]{10,15}$");

    /**
     * Validate UUID
     */
    public void validateUUID(UUID uuid) {
        if (uuid == null) {
            throw new InvalidRequestException("UUID cannot be null");
        }
    }

    /**
     * Validate UUID string
     */
    public void validateUUID(String uuidString) {
        if (uuidString == null || uuidString.trim().isEmpty()) {
            throw new InvalidRequestException("UUID string cannot be null or empty");
        }

        try {
            UUID.fromString(uuidString);
        } catch (IllegalArgumentException e) {
            throw new InvalidRequestException("Invalid UUID format: " + uuidString);
        }
    }

    /**
     * Validate email format
     */
    public boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validate URL format
     */
    public boolean isValidUrl(String url) {
        if (url == null || url.isEmpty()) {
            return true; // Optional field
        }
        return URL_PATTERN.matcher(url).matches();
    }

    /**
     * Validate phone number format
     */
    public boolean isValidPhoneNumber(String phone) {
        if (phone == null || phone.isEmpty()) {
            return true; // Optional field
        }
        return PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * Validate pageable
     */
    public void validatePageable(Pageable pageable) {
        if (pageable == null) {
            throw new InvalidRequestException("Pageable cannot be null");
        }

        if (pageable.getPageNumber() < 0) {
            throw new InvalidRequestException("Page number must be >= 0");
        }

        if (pageable.getPageSize() <= 0 || pageable.getPageSize() > 1000) {
            throw new InvalidRequestException("Page size must be between 1 and 1000");
        }
    }

    /**
     * Validate string input
     */
    public void validateStringInput(String input, int minLength, int maxLength, String fieldName) {
        if (input == null || input.trim().isEmpty()) {
            throw new InvalidRequestException(fieldName + " cannot be null or empty");
        }

        if (input.length() < minLength) {
            throw new InvalidRequestException(fieldName + " must be at least " + minLength + " characters");
        }

        if (input.length() > maxLength) {
            throw new InvalidRequestException(fieldName + " must not exceed " + maxLength + " characters");
        }
    }

    /**
     * Sanitize HTML input to prevent XSS
     */
    public String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }

        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    /**
     * Trim and normalize string
     */
    public String normalizeString(String input) {
        if (input == null) {
            return null;
        }
        return input.trim().replaceAll("\\s+", " ");
    }

    /**
     * Validate string not blank
     */
    public void validateNotBlank(String input, String fieldName) {
        if (input == null || input.trim().isEmpty()) {
            throw new InvalidRequestException(fieldName + " cannot be null or empty");
        }
    }

    /**
     * Validate collection not empty (for pageable or list validation)
     */
    public <T> void validateNotEmpty(T[] array, String fieldName) {
        if (array == null || array.length == 0) {
            throw new InvalidRequestException(fieldName + " cannot be empty");
        }
    }
}
