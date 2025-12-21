package syncqubits.ai.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Update Testimonial Request DTO")
public class UpdateTestimonialRequestDto {

    @NotNull(message = "Testimonial ID is required")
    @Schema(description = "Testimonial ID", example = "550e8400-e29b-41d4-a716-446655440000", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID id;

    @Size(min = 2, max = 100, message = "Client name must be between 2 and 100 characters")
    @Schema(description = "Client name", example = "John Doe")
    private String name;

    @Size(min = 10, max = 5000, message = "Content must be between 10 and 5000 characters")
    @Schema(description = "Testimonial content", example = "Great product and excellent service")
    private String content;

    @Pattern(regexp = "^(https?://)?([\\da-z\\.-]+)\\.([a-z\\.]{2,6})(/[/\\w \\.-]*)*/?$|^$",
            message = "Image URL must be a valid URL or empty")
    @Schema(description = "Image URL", example = "https://example.com/image.jpg")
    private String imageUrl;

    @Size(max = 100, message = "Designation must not exceed 100 characters")
    @Schema(description = "Client designation", example = "Software Engineer")
    private String designation;

    @Size(max = 100, message = "Company must not exceed 100 characters")
    @Schema(description = "Client company", example = "Tech Corp")
    private String company;

    @Email(message = "Email should be valid")
    @Schema(description = "Client email", example = "john@example.com")
    private String email;

    @Pattern(regexp = "^[+]?[0-9]{10,15}$|^$", message = "Phone number must be valid or empty")
    @Schema(description = "Client phone number", example = "+1234567890")
    private String phone;
}

