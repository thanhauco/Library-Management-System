package com.library.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * CORS (Cross-Origin Resource Sharing) configuration for the API.
 * 
 * This configuration allows frontend applications hosted on different
 * domains to access the Library Management System API endpoints.
 * 
 * Security considerations:
 * - In development, allows all origins for convenience
 * - In production, should be restricted to specific allowed domains
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Configuration
public class CorsConfig {

    @Value("${library.cors.allowed-origins:*}")
    private String allowedOrigins;

    @Value("${library.cors.allowed-methods:GET,POST,PUT,DELETE,PATCH,OPTIONS}")
    private String allowedMethods;

    @Value("${library.cors.allowed-headers:*}")
    private String allowedHeaders;

    @Value("${library.cors.max-age:3600}")
    private Long maxAge;

    private static final String API_PATTERN = "/api/**";

    /**
     * Creates a CORS filter bean for processing CORS requests.
     * 
     * @return CorsFilter configured with the application's CORS settings
     */
    @Bean
    public CorsFilter corsFilter() {
        return new CorsFilter(corsConfigurationSource());
    }

    /**
     * Creates and configures the CORS configuration source.
     * 
     * @return CorsConfigurationSource with URL-based configuration
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Configure allowed origins
        if ("*".equals(allowedOrigins)) {
            configuration.setAllowedOriginPatterns(Collections.singletonList("*"));
        } else {
            configuration.setAllowedOrigins(parseCommaSeparated(allowedOrigins));
        }
        
        // Configure allowed HTTP methods
        configuration.setAllowedMethods(parseCommaSeparated(allowedMethods));
        
        // Configure allowed headers
        if ("*".equals(allowedHeaders)) {
            configuration.setAllowedHeaders(Collections.singletonList("*"));
        } else {
            configuration.setAllowedHeaders(parseCommaSeparated(allowedHeaders));
        }
        
        // Configure exposed headers (headers that the browser can access)
        configuration.setExposedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "X-Total-Count",
                "X-Page-Number",
                "X-Page-Size",
                "X-Total-Pages",
                "Link"
        ));
        
        // Allow credentials (cookies, authorization headers)
        configuration.setAllowCredentials(true);
        
        // Configure preflight cache duration
        configuration.setMaxAge(maxAge);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration(API_PATTERN, configuration);
        
        // Also apply to actuator endpoints
        source.registerCorsConfiguration("/actuator/**", configuration);
        
        return source;
    }

    /**
     * Parses a comma-separated string into a list of trimmed strings.
     * 
     * @param value the comma-separated string
     * @return list of individual values
     */
    private List<String> parseCommaSeparated(String value) {
        if (value == null || value.isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.asList(value.split("\\s*,\\s*"));
    }
}
