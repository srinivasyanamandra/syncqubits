package syncqubits.ai.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import syncqubits.ai.enums.TestimonialStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Testimonial Response DTO")
public class TestimonialResponseDto {

    @Schema(description = "Testimonial ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "Client name", example = "John Doe")
    private String name;

    @Schema(description = "Testimonial content", example = "Great product and excellent service")
    private String content;

    @Schema(description = "Image URL", example = "https://example.com/image.jpg")
    private String imageUrl;

    @Schema(description = "Client designation", example = "Software Engineer")
    private String designation;

    @Schema(description = "Client company", example = "Tech Corp")
    private String company;

    @Schema(description = "Client email", example = "john@example.com")
    private String email;

    @Schema(description = "Client phone number", example = "+1234567890")
    private String phone;

    @Schema(description = "Testimonial status", example = "PENDING", requiredMode = Schema.RequiredMode.REQUIRED)
    private TestimonialStatus status;

    @Schema(description = "User ID who approved", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID approvedBy;

    @Schema(description = "User ID who rejected", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID rejectedBy;

    @Schema(description = "Approval timestamp", example = "2025-12-20T10:30:00")
    private LocalDateTime approvedAt;

    @Schema(description = "Rejection timestamp", example = "2025-12-20T10:30:00")
    private LocalDateTime rejectedAt;

    @Schema(description = "Rejection reason", example = "Inappropriate content")
    private String rejectionReason;

    @Schema(description = "Account active status", example = "true")
    private Boolean isActive;

    @Schema(description = "Created timestamp", example = "2025-12-20T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Updated timestamp", example = "2025-12-20T10:30:00")
    private LocalDateTime updatedAt;

    @Schema(description = "Created by user ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID createdBy;

    @Schema(description = "Updated by user ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID updatedBy;
}

