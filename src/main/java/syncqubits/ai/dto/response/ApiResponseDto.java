package syncqubits.ai.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard API Response DTO")
public class ApiResponseDto<T> {

    @Schema(description = "Response success flag", example = "true")
    private Boolean success;

    @Schema(description = "Response status code", example = "200")
    private Integer statusCode;

    @Schema(description = "Response message", example = "Operation successful")
    private String message;

    @Schema(description = "Response data/payload")
    private T data;

    @Schema(description = "Error details (only in case of error)")
    private ErrorDetailDto error;

    public static <T> ApiResponseDto<T> success(Integer statusCode, String message, T data) {
        return ApiResponseDto.<T>builder()
                .success(true)
                .statusCode(statusCode)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponseDto<T> success(Integer statusCode, String message) {
        return ApiResponseDto.<T>builder()
                .success(true)
                .statusCode(statusCode)
                .message(message)
                .build();
    }

    public static <T> ApiResponseDto<T> failure(Integer statusCode, String message, ErrorDetailDto error) {
        return ApiResponseDto.<T>builder()
                .success(false)
                .statusCode(statusCode)
                .message(message)
                .error(error)
                .build();
    }

    public static <T> ApiResponseDto<T> failure(Integer statusCode, String message) {
        return ApiResponseDto.<T>builder()
                .success(false)
                .statusCode(statusCode)
                .message(message)
                .build();
    }
}

