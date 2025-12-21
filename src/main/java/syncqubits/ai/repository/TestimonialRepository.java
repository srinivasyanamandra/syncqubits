package syncqubits.ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import syncqubits.ai.entity.Testinomials;
import syncqubits.ai.enums.TestimonialStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TestimonialRepository extends JpaRepository<Testinomials, UUID> {

    /**
     * Find testimonial by email
     */
    Optional<Testinomials> findByEmail(String email);

    /**
     * Find all testimonials by status
     */
    List<Testinomials> findByStatus(TestimonialStatus status);

    /**
     * Find all active testimonials by status
     */
    @Query("SELECT t FROM Testinomials t WHERE t.status = :status AND t.isActive = true")
    List<Testinomials> findActiveByStatus(@Param("status") TestimonialStatus status);

    /**
     * Check if testimonial exists by email
     */
    boolean existsByEmail(String email);

    /**
     * Find all active testimonials
     */
    @Query("SELECT t FROM Testinomials t WHERE t.isActive = true ORDER BY t.createdAt DESC")
    List<Testinomials> findAllActive();
}

