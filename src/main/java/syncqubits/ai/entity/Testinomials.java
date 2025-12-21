package syncqubits.ai.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import syncqubits.ai.enums.TestimonialStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Table(name = "testimonials", indexes = {
        @Index(name = "idx_testimonials_status", columnList = "status"),
        @Index(name = "idx_testimonials_email", columnList = "email"),
        @Index(name = "idx_testimonials_created_at", columnList = "created_at")
})
public class Testinomials extends BaseEntity {

    @NotBlank(message = "Client name is required")
    @Size(min = 2, max = 100, message = "Client name must be between 2 and 100 characters")
    @Column(name = "client_name", nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Content is required")
    @Size(min = 10, max = 5000, message = "Content must be between 10 and 5000 characters")
    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    @Pattern(regexp = "^(https?://)?([\\da-z\\.-]+)\\.([a-z\\.]{2,6})(/[/\\w \\.-]*)*/?$|^$",
            message = "Image URL must be a valid URL or empty")
    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    @Size(max = 100, message = "Designation must not exceed 100 characters")
    @Column(name = "designation", length = 100)
    private String designation;

    @Size(max = 100, message = "Company must not exceed 100 characters")
    @Column(name = "company", length = 100)
    private String company;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Pattern(regexp = "^[+]?[0-9]{10,15}$|^$", message = "Phone number must be valid or empty")
    @Column(name = "phone", length = 20)
    private String phone;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TestimonialStatus status = TestimonialStatus.PENDING;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "rejected_by")
    private UUID rejectedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @Size(max = 1000, message = "Rejection reason must not exceed 1000 characters")
    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @PrePersist
    @Override
    protected void onCreate() {
        super.onCreate();
        if (this.status == null) {
            this.status = TestimonialStatus.PENDING;
        }
    }
}
