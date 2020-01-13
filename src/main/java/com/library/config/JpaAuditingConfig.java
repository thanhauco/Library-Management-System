package com.library.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

/**
 * JPA Auditing configuration for automatic population of audit fields.
 * 
 * This configuration enables automatic tracking of:
 * - createdBy: The user who created the entity
 * - createdDate: The timestamp when the entity was created
 * - lastModifiedBy: The user who last modified the entity
 * - lastModifiedDate: The timestamp of the last modification
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Configuration
@EnableJpaAuditing(
        auditorAwareRef = "auditorProvider",
        dateTimeProviderRef = "dateTimeProvider"
)
@EnableJpaRepositories(basePackages = "com.library.repository")
@EnableTransactionManagement
public class JpaAuditingConfig {

    private static final String SYSTEM_USER = "SYSTEM";
    private static final ZoneId DEFAULT_ZONE = ZoneId.of("UTC");

    /**
     * Provides the current auditor (user) for entity changes.
     * 
     * In a real application, this would be integrated with Spring Security
     * to return the currently authenticated user. For now, it returns
     * a system user placeholder.
     * 
     * @return AuditorAware bean providing the current auditor
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return new AuditorAwareImpl();
    }

    /**
     * Provides the current date/time for audit timestamps.
     * 
     * Uses UTC timezone for consistency across different server locations.
     * 
     * @return DateTimeProvider bean providing current date/time
     */
    @Bean
    public DateTimeProvider dateTimeProvider() {
        return () -> Optional.of(LocalDateTime.now(DEFAULT_ZONE));
    }

    /**
     * Implementation of AuditorAware that provides the current user.
     * 
     * This implementation returns a placeholder value. In production,
     * this should be integrated with Spring Security's SecurityContextHolder
     * to return the actual authenticated user.
     */
    private static class AuditorAwareImpl implements AuditorAware<String> {

        /**
         * Returns the current auditor's identifier.
         * 
         * TODO: Integrate with Spring Security in Phase 2
         * Example implementation:
         * <pre>
         * Authentication auth = SecurityContextHolder.getContext().getAuthentication();
         * if (auth == null || !auth.isAuthenticated()) {
         *     return Optional.of(SYSTEM_USER);
         * }
         * return Optional.of(auth.getName());
         * </pre>
         * 
         * @return Optional containing the current auditor's identifier
         */
        @Override
        public Optional<String> getCurrentAuditor() {
            // For Phase 1, return system user
            // This will be enhanced in Phase 2 with Spring Security integration
            return Optional.of(SYSTEM_USER);
        }
    }
}
