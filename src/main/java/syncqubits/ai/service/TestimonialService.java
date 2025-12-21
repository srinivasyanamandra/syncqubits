package syncqubits.ai.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import syncqubits.ai.dto.request.CreateTestimonialRequestDto;
import syncqubits.ai.dto.request.UpdateTestimonialRequestDto;
import syncqubits.ai.dto.response.PaginationResponseDto;
import syncqubits.ai.dto.response.TestimonialResponseDto;
import syncqubits.ai.enums.TestimonialStatus;

import java.util.UUID;

public interface TestimonialService {

    /**
     * Create a new testimonial
     */
    TestimonialResponseDto create(CreateTestimonialRequestDto requestDto);

    /**
     * Get testimonial by ID
     */
    TestimonialResponseDto getById(UUID id);

    /**
     * Update testimonial by ID
     */
    TestimonialResponseDto update(UpdateTestimonialRequestDto requestDto);

    /**
     * Delete testimonial (soft delete)
     */
    void delete(UUID id);

    /**
     * Get all testimonials with pagination
     */
    PaginationResponseDto<TestimonialResponseDto> getAll(Pageable pageable);

    /**
     * Get testimonials by status with pagination
     */
    PaginationResponseDto<TestimonialResponseDto> getByStatus(TestimonialStatus status, Pageable pageable);

    /**
     * Approve testimonial
     */
    TestimonialResponseDto approve(UUID id, UUID approverId);

    /**
     * Reject testimonial with reason
     */
    TestimonialResponseDto reject(UUID id, UUID rejectedBy, String rejectionReason);

    /**
     * Check if testimonial exists by email
     */
    boolean existsByEmail(String email);
}

