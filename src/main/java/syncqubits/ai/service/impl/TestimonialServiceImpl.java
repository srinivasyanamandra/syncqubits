package syncqubits.ai.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import syncqubits.ai.dto.request.CreateTestimonialRequestDto;
import syncqubits.ai.dto.request.UpdateTestimonialRequestDto;
import syncqubits.ai.dto.response.PaginationResponseDto;
import syncqubits.ai.dto.response.TestimonialResponseDto;
import syncqubits.ai.entity.Testinomials;
import syncqubits.ai.enums.TestimonialStatus;
import syncqubits.ai.exception.InvalidRequestException;
import syncqubits.ai.exception.OperationNotAllowedException;
import syncqubits.ai.exception.ResourceNotFoundException;
import syncqubits.ai.exception.TestimonialException;
import syncqubits.ai.mapper.TestimonialMapper;
import syncqubits.ai.repository.TestimonialRepository;
import syncqubits.ai.service.TestimonialService;
import syncqubits.ai.utility.ValidationUtility;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class TestimonialServiceImpl implements TestimonialService {

    private final TestimonialRepository testimonialRepository;
    private final TestimonialMapper testimonialMapper;
    private final ValidationUtility validationUtility;

    @Override
    public TestimonialResponseDto create(CreateTestimonialRequestDto requestDto) {
        log.info("Creating testimonial for email: {}", requestDto.getEmail());

        try {
            // Validate that email doesn't already exist
            if (testimonialRepository.existsByEmail(requestDto.getEmail())) {
                throw new InvalidRequestException("Testimonial with email already exists: " + requestDto.getEmail());
            }

            // Map DTO to entity
            Testinomials testimonial = testimonialMapper.toEntity(requestDto);
            testimonial.setStatus(TestimonialStatus.PENDING);

            // Save entity
            Testinomials savedTestimonial = testimonialRepository.save(testimonial);
            log.info("Testimonial created successfully with ID: {}", savedTestimonial.getId());

            return testimonialMapper.toResponseDto(savedTestimonial);
        } catch (InvalidRequestException e) {
            log.warn("Invalid request while creating testimonial: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error creating testimonial", e);
            throw new TestimonialException("Failed to create testimonial: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public TestimonialResponseDto getById(UUID id) {
        log.info("Fetching testimonial with ID: {}", id);

        try {
            validationUtility.validateUUID(id);

            Testinomials testimonial = testimonialRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Testimonial", id.toString()));

            return testimonialMapper.toResponseDto(testimonial);
        } catch (ResourceNotFoundException e) {
            log.warn("Testimonial not found with ID: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Error fetching testimonial with ID: {}", id, e);
            throw new TestimonialException("Failed to fetch testimonial: " + e.getMessage());
        }
    }

    @Override
    public TestimonialResponseDto update(UpdateTestimonialRequestDto requestDto) {
        log.info("Updating testimonial with ID: {}", requestDto.getId());

        try {
            validationUtility.validateUUID(requestDto.getId());

            Testinomials testimonial = testimonialRepository.findById(requestDto.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Testimonial", requestDto.getId().toString()));

            // Check if testimonial is in a state that can be updated
            if (testimonial.getStatus() == TestimonialStatus.APPROVED) {
                throw new OperationNotAllowedException("Cannot update an approved testimonial");
            }

            // Check if email is being changed and validate uniqueness
            if (requestDto.getEmail() != null && !requestDto.getEmail().equals(testimonial.getEmail())) {
                if (testimonialRepository.existsByEmail(requestDto.getEmail())) {
                    throw new InvalidRequestException("Testimonial with this email already exists");
                }
            }

            // Update only non-null fields
            testimonialMapper.updateEntityFromDto(requestDto, testimonial);

            Testinomials updatedTestimonial = testimonialRepository.save(testimonial);
            log.info("Testimonial updated successfully with ID: {}", updatedTestimonial.getId());

            return testimonialMapper.toResponseDto(updatedTestimonial);
        } catch (ResourceNotFoundException | OperationNotAllowedException | InvalidRequestException e) {
            log.warn("Error updating testimonial: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error updating testimonial with ID: {}", requestDto.getId(), e);
            throw new TestimonialException("Failed to update testimonial: " + e.getMessage());
        }
    }

    @Override
    public void delete(UUID id) {
        log.info("Deleting testimonial with ID: {}", id);

        try {
            validationUtility.validateUUID(id);

            Testinomials testimonial = testimonialRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Testimonial", id.toString()));

            // Soft delete
            testimonial.setIsActive(false);
            testimonialRepository.save(testimonial);
            log.info("Testimonial deleted successfully with ID: {}", id);
        } catch (ResourceNotFoundException e) {
            log.warn("Cannot delete testimonial - not found with ID: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Error deleting testimonial with ID: {}", id, e);
            throw new TestimonialException("Failed to delete testimonial: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponseDto<TestimonialResponseDto> getAll(Pageable pageable) {
        log.info("Fetching all testimonials with pagination - page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

        try {
            validationUtility.validatePageable(pageable);

            Page<Testinomials> page = testimonialRepository.findAll(pageable);
            List<TestimonialResponseDto> content = testimonialMapper.toResponseDtoList(page.getContent());

            return PaginationResponseDto.of(
                    content,
                    page.getNumber(),
                    page.getSize(),
                    page.getTotalElements(),
                    page.getTotalPages(),
                    page.isFirst(),
                    page.isLast(),
                    page.hasNext(),
                    page.hasPrevious()
            );
        } catch (Exception e) {
            log.error("Error fetching testimonials with pagination", e);
            throw new TestimonialException("Failed to fetch testimonials: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponseDto<TestimonialResponseDto> getByStatus(TestimonialStatus status, Pageable pageable) {
        log.info("Fetching testimonials by status: {} with pagination", status);

        try {
            if (status == null) {
                throw new InvalidRequestException("Status parameter is required");
            }

            validationUtility.validatePageable(pageable);

            // Note: Using custom query method would require implementing PagedRepository
            // For now, using findAll and filtering
            Page<Testinomials> page = testimonialRepository.findAll(pageable);
            List<Testinomials> filtered = page.getContent().stream()
                    .filter(t -> t.getStatus() == status)
                    .toList();

            List<TestimonialResponseDto> content = testimonialMapper.toResponseDtoList(filtered);

            return PaginationResponseDto.of(
                    content,
                    page.getNumber(),
                    page.getSize(),
                    (long) filtered.size(),
                    1,
                    true,
                    true,
                    false,
                    false
            );
        } catch (InvalidRequestException e) {
            log.warn("Invalid request while fetching testimonials by status: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error fetching testimonials by status: {}", status, e);
            throw new TestimonialException("Failed to fetch testimonials by status: " + e.getMessage());
        }
    }

    @Override
    public TestimonialResponseDto approve(UUID id, UUID approverId) {
        log.info("Approving testimonial with ID: {}", id);

        try {
            validationUtility.validateUUID(id);
            validationUtility.validateUUID(approverId);

            Testinomials testimonial = testimonialRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Testimonial", id.toString()));

            if (testimonial.getStatus() == TestimonialStatus.APPROVED) {
                throw new OperationNotAllowedException("Testimonial is already approved");
            }

            if (testimonial.getStatus() == TestimonialStatus.REJECTED) {
                throw new OperationNotAllowedException("Cannot approve a rejected testimonial");
            }

            testimonial.setStatus(TestimonialStatus.APPROVED);
            testimonial.setApprovedBy(approverId);
            testimonial.setApprovedAt(LocalDateTime.now());

            Testinomials updatedTestimonial = testimonialRepository.save(testimonial);
            log.info("Testimonial approved successfully with ID: {}", updatedTestimonial.getId());

            return testimonialMapper.toResponseDto(updatedTestimonial);
        } catch (ResourceNotFoundException | OperationNotAllowedException e) {
            log.warn("Error approving testimonial: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error approving testimonial with ID: {}", id, e);
            throw new TestimonialException("Failed to approve testimonial: " + e.getMessage());
        }
    }

    @Override
    public TestimonialResponseDto reject(UUID id, UUID rejectedBy, String rejectionReason) {
        log.info("Rejecting testimonial with ID: {}", id);

        try {
            validationUtility.validateUUID(id);
            validationUtility.validateUUID(rejectedBy);

            if (rejectionReason == null || rejectionReason.trim().isEmpty()) {
                throw new InvalidRequestException("Rejection reason is required");
            }

            Testinomials testimonial = testimonialRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Testimonial", id.toString()));

            if (testimonial.getStatus() == TestimonialStatus.REJECTED) {
                throw new OperationNotAllowedException("Testimonial is already rejected");
            }

            if (testimonial.getStatus() == TestimonialStatus.APPROVED) {
                throw new OperationNotAllowedException("Cannot reject an approved testimonial");
            }

            testimonial.setStatus(TestimonialStatus.REJECTED);
            testimonial.setRejectedBy(rejectedBy);
            testimonial.setRejectionReason(rejectionReason);
            testimonial.setRejectedAt(LocalDateTime.now());

            Testinomials updatedTestimonial = testimonialRepository.save(testimonial);
            log.info("Testimonial rejected successfully with ID: {}", updatedTestimonial.getId());

            return testimonialMapper.toResponseDto(updatedTestimonial);
        } catch (ResourceNotFoundException | OperationNotAllowedException | InvalidRequestException e) {
            log.warn("Error rejecting testimonial: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error rejecting testimonial with ID: {}", id, e);
            throw new TestimonialException("Failed to reject testimonial: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return testimonialRepository.existsByEmail(email);
    }
}

