package syncqubits.ai.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Create Testimonial Request DTO")
public class CreateTestimonialRequestDto {

    @NotBlank(message = "Client name is required")
    @Size(min = 2, max = 100, message = "Client name must be between 2 and 100 characters")
    @Schema(description = "Client name", example = "John Doe", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank(message = "Content is required")
    @Size(min = 10, max = 5000, message = "Content must be between 10 and 5000 characters")
    @Schema(description = "Testimonial content", example = "Great product and excellent service", requiredMode = Schema.RequiredMode.REQUIRED)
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

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Schema(description = "Client email", example = "john@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Pattern(regexp = "^[+]?[0-9]{10,15}$|^$", message = "Phone number must be valid or empty")
    @Schema(description = "Client phone number", example = "+1234567890")
    private String phone;
}

