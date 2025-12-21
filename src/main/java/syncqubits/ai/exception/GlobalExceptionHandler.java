package syncqubits.ai.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import syncqubits.ai.dto.response.ApiResponseDto;
import syncqubits.ai.dto.response.ErrorDetailDto;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle ResourceNotFoundException
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseDto<?>> handleResourceNotFoundException(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        log.warn("Resource not found: {}", ex.getMessage());

        ErrorDetailDto errorDetail = ErrorDetailDto.builder()
                .errorCode(ex.getErrorCode())
                .description(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .httpStatus(HttpStatus.NOT_FOUND.value())
                .path(request.getRequestURI())
                .build();

        ApiResponseDto<?> response = ApiResponseDto.failure(
                HttpStatus.NOT_FOUND.value(),
                "Resource not found",
                errorDetail
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Handle InvalidRequestException
     */
    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ApiResponseDto<?>> handleInvalidRequestException(
            InvalidRequestException ex,
            HttpServletRequest request) {

        log.warn("Invalid request: {}", ex.getMessage());

        ErrorDetailDto errorDetail = ErrorDetailDto.builder()
                .errorCode(ex.getErrorCode())
                .description(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .path(request.getRequestURI())
                .build();

        ApiResponseDto<?> response = ApiResponseDto.failure(
                HttpStatus.BAD_REQUEST.value(),
                "Invalid request",
                errorDetail
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Handle UnauthorizedException
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponseDto<?>> handleUnauthorizedException(
            UnauthorizedException ex,
            HttpServletRequest request) {

        log.warn("Unauthorized access attempt: {}", ex.getMessage());

        ErrorDetailDto errorDetail = ErrorDetailDto.builder()
                .errorCode(ex.getErrorCode())
                .description(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .httpStatus(HttpStatus.UNAUTHORIZED.value())
                .path(request.getRequestURI())
                .build();

        ApiResponseDto<?> response = ApiResponseDto.failure(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                errorDetail
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    /**
     * Handle OperationNotAllowedException
     */
    @ExceptionHandler(OperationNotAllowedException.class)
    public ResponseEntity<ApiResponseDto<?>> handleOperationNotAllowedException(
            OperationNotAllowedException ex,
            HttpServletRequest request) {

        log.warn("Operation not allowed: {}", ex.getMessage());

        ErrorDetailDto errorDetail = ErrorDetailDto.builder()
                .errorCode(ex.getErrorCode())
                .description(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .httpStatus(HttpStatus.CONFLICT.value())
                .path(request.getRequestURI())
                .build();

        ApiResponseDto<?> response = ApiResponseDto.failure(
                HttpStatus.CONFLICT.value(),
                "Operation not allowed",
                errorDetail
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    /**
     * Handle MethodArgumentNotValidException (Validation errors)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDto<?>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        log.warn("Validation error: {}", ex.getMessage());

        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            fieldErrors.put(fieldName, errorMessage);
        });

        ErrorDetailDto errorDetail = ErrorDetailDto.builder()
                .errorCode("VALIDATION_ERROR")
                .description("One or more validation errors occurred")
                .timestamp(LocalDateTime.now())
                .httpStatus(HttpStatus.BAD_REQUEST.value())
                .path(request.getRequestURI())
                .fieldErrors(fieldErrors)
                .build();

        ApiResponseDto<?> response = ApiResponseDto.failure(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed",
                errorDetail
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Handle TestimonialException
     */
    @ExceptionHandler(TestimonialException.class)
    public ResponseEntity<ApiResponseDto<?>> handleTestimonialException(
            TestimonialException ex,
            HttpServletRequest request) {

        log.error("Testimonial exception: {}", ex.getMessage(), ex);

        ErrorDetailDto errorDetail = ErrorDetailDto.builder()
                .errorCode(ex.getErrorCode())
                .description(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .httpStatus(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .path(request.getRequestURI())
                .build();

        ApiResponseDto<?> response = ApiResponseDto.failure(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An error occurred",
                errorDetail
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * Handle generic Exception
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDto<?>> handleGenericException(
            Exception ex,
            HttpServletRequest request) {

        log.error("Unexpected error: {}", ex.getMessage(), ex);

        ErrorDetailDto errorDetail = ErrorDetailDto.builder()
                .errorCode("INTERNAL_SERVER_ERROR")
                .description("An unexpected error occurred. Please try again later.")
                .timestamp(LocalDateTime.now())
                .httpStatus(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .path(request.getRequestURI())
                .build();

        ApiResponseDto<?> response = ApiResponseDto.failure(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal server error",
                errorDetail
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}

