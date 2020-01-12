package com.library.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.service.Tag;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * Swagger/OpenAPI 3.0 configuration for API documentation.
 * 
 * Provides interactive API documentation accessible at /swagger-ui/
 * This configuration sets up the Docket bean that scans all controllers
 * and generates API documentation automatically.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Configuration
public class SwaggerConfig {

    @Value("${spring.application.name:Library Management System}")
    private String applicationName;
    
    @Value("${info.app.version:1.0.0}")
    private String applicationVersion;

    /**
     * Tag constants for organizing API endpoints in Swagger UI.
     */
    public static final String TAG_BOOKS = "Books";
    public static final String TAG_AUTHORS = "Authors";
    public static final String TAG_CATEGORIES = "Categories";
    public static final String TAG_PUBLISHERS = "Publishers";

    /**
     * Creates and configures the main Docket bean for Swagger.
     * 
     * @return configured Docket instance
     */
    @Bean
    public Docket apiDocket() {
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(buildApiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.library.controller"))
                .paths(PathSelectors.ant("/api/**"))
                .build()
                .tags(
                    new Tag(TAG_BOOKS, "Operations for managing library books"),
                    new Tag(TAG_AUTHORS, "Operations for managing book authors"),
                    new Tag(TAG_CATEGORIES, "Operations for managing book categories"),
                    new Tag(TAG_PUBLISHERS, "Operations for managing book publishers")
                )
                .directModelSubstitute(LocalDate.class, String.class)
                .directModelSubstitute(LocalDateTime.class, String.class)
                .directModelSubstitute(Date.class, String.class)
                .useDefaultResponseMessages(false);
    }

    /**
     * Builds the API information displayed in Swagger UI header.
     * 
     * @return ApiInfo with application metadata
     */
    private ApiInfo buildApiInfo() {
        return new ApiInfoBuilder()
                .title(applicationName + " API")
                .description(buildApiDescription())
                .version(applicationVersion)
                .contact(new Contact(
                        "Library Development Team",
                        "https://library.example.com",
                        "dev@library.example.com"
                ))
                .license("MIT License")
                .licenseUrl("https://opensource.org/licenses/MIT")
                .build();
    }

    /**
     * Builds a detailed description for the API documentation.
     * 
     * @return HTML-formatted description string
     */
    private String buildApiDescription() {
        return "<h3>Library Management System REST API</h3>" +
               "<p>This API provides comprehensive endpoints for managing a library system.</p>" +
               "<h4>Features:</h4>" +
               "<ul>" +
               "<li><strong>Book Management</strong> - Create, read, update, and delete books</li>" +
               "<li><strong>Author Management</strong> - Manage author information and their books</li>" +
               "<li><strong>Category Management</strong> - Organize books by categories</li>" +
               "<li><strong>Publisher Management</strong> - Track book publishers</li>" +
               "</ul>" +
               "<h4>API Version:</h4>" +
               "<p>Version 1.0 - Released September 2020</p>" +
               "<h4>Authentication:</h4>" +
               "<p>This version uses basic authentication. JWT support coming in v2.0.</p>";
    }
}
