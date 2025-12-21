package syncqubits.ai.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import syncqubits.ai.dto.request.CreateTestimonialRequestDto;
import syncqubits.ai.dto.request.UpdateTestimonialRequestDto;
import syncqubits.ai.dto.response.TestimonialResponseDto;
import syncqubits.ai.entity.Testinomials;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TestimonialMapper {

    /**
     * Map CreateTestimonialRequestDto to Testimonials entity
     */
    Testinomials toEntity(CreateTestimonialRequestDto requestDto);

    /**
     * Map Testimonials entity to TestimonialResponseDto
     */
    TestimonialResponseDto toResponseDto(Testinomials testimonial);

    /**
     * Update Testimonials entity from UpdateTestimonialRequestDto
     * Only non-null fields will be updated
     */
    void updateEntityFromDto(UpdateTestimonialRequestDto requestDto, @MappingTarget Testinomials testimonial);

    /**
     * Map list of Testimonials entities to list of TestimonialResponseDtos
     */
    List<TestimonialResponseDto> toResponseDtoList(List<Testinomials> testimonials);
}

