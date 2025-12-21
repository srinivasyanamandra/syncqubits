package syncqubits.ai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.util.Optional;
import java.util.UUID;

@Configuration
@EnableJpaRepositories(
        basePackages = "syncqubits.ai.repository",
        repositoryImplementationPostfix = "Impl"
)
@EnableTransactionManagement
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaConfig {

    /**
     * Provide auditor for @CreatedBy and @LastModifiedBy annotations
     * In a real application, this would get the current user from security context
     */
    @Bean
    public AuditorAware<UUID> auditorProvider() {
        return () -> {
            // TODO: Replace with actual current user from SecurityContextHolder
            // For now, return empty (audit fields will be null if not set manually)
            return Optional.empty();
        };
    }
}

