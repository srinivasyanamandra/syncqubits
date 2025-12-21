package syncqubits.ai.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import syncqubits.ai.dto.request.CreateTestimonialRequestDto;
import syncqubits.ai.dto.request.UpdateTestimonialRequestDto;
import syncqubits.ai.dto.response.ApiResponseDto;
import syncqubits.ai.dto.response.PaginationResponseDto;
import syncqubits.ai.dto.response.TestimonialResponseDto;
import syncqubits.ai.enums.TestimonialStatus;
import syncqubits.ai.service.TestimonialService;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/testimonials")
@RequiredArgsConstructor
@Tag(name = "Testimonials", description = "APIs for managing testimonials")
public class TestimonialController {

    private final TestimonialService testimonialService;

    /**
     * Create a new testimonial
     */
    @PostMapping
    @Operation(summary = "Create a new testimonial", description = "Create a new testimonial with provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Testimonial created successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponseDto<TestimonialResponseDto>> create(
            @Valid @RequestBody CreateTestimonialRequestDto requestDto) {

        log.info("Creating testimonial with email: {}", requestDto.getEmail());
        TestimonialResponseDto response = testimonialService.create(requestDto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.success(HttpStatus.CREATED.value(), "Testimonial created successfully", response));
    }

    /**
     * Get testimonial by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get testimonial by ID", description = "Retrieve a specific testimonial by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Testimonial retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Testimonial not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponseDto<TestimonialResponseDto>> getById(
            @Parameter(description = "Testimonial ID", required = true, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id) {

        log.info("Fetching testimonial with ID: {}", id);
        TestimonialResponseDto response = testimonialService.getById(id);

        return ResponseEntity.ok(ApiResponseDto.success(HttpStatus.OK.value(), "Testimonial retrieved successfully", response));
    }

    /**
     * Update testimonial
     */
    @PutMapping
    @Operation(summary = "Update testimonial", description = "Update an existing testimonial with partial or complete details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Testimonial updated successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "404", description = "Testimonial not found"),
            @ApiResponse(responseCode = "409", description = "Operation not allowed"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponseDto<TestimonialResponseDto>> update(
            @Valid @RequestBody UpdateTestimonialRequestDto requestDto) {

        log.info("Updating testimonial with ID: {}", requestDto.getId());
        TestimonialResponseDto response = testimonialService.update(requestDto);

        return ResponseEntity.ok(ApiResponseDto.success(HttpStatus.OK.value(), "Testimonial updated successfully", response));
    }

    /**
     * Delete testimonial (soft delete)
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete testimonial", description = "Delete a testimonial (soft delete - marks as inactive)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Testimonial deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Testimonial not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Testimonial ID", required = true, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id) {

        log.info("Deleting testimonial with ID: {}", id);
        testimonialService.delete(id);

        return ResponseEntity.noContent().build();
    }

    /**
     * Get all testimonials with pagination
     */
    @GetMapping
    @Operation(summary = "Get all testimonials", description = "Retrieve all testimonials with pagination and sorting support")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Testimonials retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponseDto<PaginationResponseDto<TestimonialResponseDto>>> getAll(
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") Integer page,

            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") Integer size,

            @Parameter(description = "Sort field", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortBy,

            @Parameter(description = "Sort direction", example = "DESC")
            @RequestParam(defaultValue = "DESC") Sort.Direction direction) {

        log.info("Fetching all testimonials - page: {}, size: {}, sortBy: {}, direction: {}", page, size, sortBy, direction);

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        PaginationResponseDto<TestimonialResponseDto> response = testimonialService.getAll(pageable);

        return ResponseEntity.ok(ApiResponseDto.success(HttpStatus.OK.value(), "Testimonials retrieved successfully", response));
    }

    /**
     * Get testimonials by status
     */
    @GetMapping("/status/{status}")
    @Operation(summary = "Get testimonials by status", description = "Retrieve testimonials filtered by status with pagination")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Testimonials retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponseDto<PaginationResponseDto<TestimonialResponseDto>>> getByStatus(
            @Parameter(description = "Testimonial status", required = true, example = "PENDING")
            @PathVariable TestimonialStatus status,

            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") Integer page,

            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") Integer size,

            @Parameter(description = "Sort field", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortBy,

            @Parameter(description = "Sort direction", example = "DESC")
            @RequestParam(defaultValue = "DESC") Sort.Direction direction) {

        log.info("Fetching testimonials by status: {}", status);

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        PaginationResponseDto<TestimonialResponseDto> response = testimonialService.getByStatus(status, pageable);

        return ResponseEntity.ok(ApiResponseDto.success(HttpStatus.OK.value(), "Testimonials retrieved successfully", response));
    }

    /**
     * Approve testimonial
     */
    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve testimonial", description = "Approve a pending testimonial")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Testimonial approved successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Testimonial not found"),
            @ApiResponse(responseCode = "409", description = "Testimonial cannot be approved in current state"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponseDto<TestimonialResponseDto>> approve(
            @Parameter(description = "Testimonial ID", required = true, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id,

            @Parameter(description = "Approver user ID", required = true, example = "550e8400-e29b-41d4-a716-446655440001")
            @RequestParam UUID approverId) {

        log.info("Approving testimonial with ID: {} by user: {}", id, approverId);
        TestimonialResponseDto response = testimonialService.approve(id, approverId);

        return ResponseEntity.ok(ApiResponseDto.success(HttpStatus.OK.value(), "Testimonial approved successfully", response));
    }

    /**
     * Reject testimonial
     */
    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject testimonial", description = "Reject a testimonial with a reason")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Testimonial rejected successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "404", description = "Testimonial not found"),
            @ApiResponse(responseCode = "409", description = "Testimonial cannot be rejected in current state"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponseDto<TestimonialResponseDto>> reject(
            @Parameter(description = "Testimonial ID", required = true, example = "550e8400-e29b-41d4-a716-446655440000")
            @PathVariable UUID id,

            @Parameter(description = "Rejector user ID", required = true, example = "550e8400-e29b-41d4-a716-446655440001")
            @RequestParam UUID rejectedBy,

            @Parameter(description = "Reason for rejection", required = true)
            @RequestParam String rejectionReason) {

        log.info("Rejecting testimonial with ID: {} by user: {}", id, rejectedBy);
        TestimonialResponseDto response = testimonialService.reject(id, rejectedBy, rejectionReason);

        return ResponseEntity.ok(ApiResponseDto.success(HttpStatus.OK.value(), "Testimonial rejected successfully", response));
    }

    /**
     * Check if email exists
     */
    @GetMapping("/check/email")
    @Operation(summary = "Check if email exists", description = "Check if a testimonial with given email already exists")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Email existence checked successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponseDto<Boolean>> checkEmailExists(
            @Parameter(description = "Email to check", required = true)
            @RequestParam String email) {

        log.info("Checking if email exists: {}", email);
        boolean exists = testimonialService.existsByEmail(email);

        return ResponseEntity.ok(ApiResponseDto.success(HttpStatus.OK.value(), "Email existence checked", exists));
    }
}

