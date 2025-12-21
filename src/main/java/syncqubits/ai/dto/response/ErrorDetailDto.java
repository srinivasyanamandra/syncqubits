package syncqubits.ai.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Error Detail DTO")
public class ErrorDetailDto {

    @Schema(description = "Error code", example = "TESTIMONIAL_NOT_FOUND")
    private String errorCode;

    @Schema(description = "Error description", example = "Testimonial not found with ID: 123")
    private String description;

    @Schema(description = "Error timestamp", example = "2025-12-20T10:30:00")
    private LocalDateTime timestamp;

    @Schema(description = "HTTP status", example = "404")
    private Integer httpStatus;

    @Schema(description = "Path", example = "/api/v1/testimonials/123")
    private String path;

    @Schema(description = "Field validation errors")
    private Map<String, String> fieldErrors;

    public static ErrorDetailDto of(String errorCode, String description) {
        return ErrorDetailDto.builder()
                .errorCode(errorCode)
                .description(description)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static ErrorDetailDto of(String errorCode, String description, Integer httpStatus, String path) {
        return ErrorDetailDto.builder()
                .errorCode(errorCode)
                .description(description)
                .timestamp(LocalDateTime.now())
                .httpStatus(httpStatus)
                .path(path)
                .build();
    }
}

