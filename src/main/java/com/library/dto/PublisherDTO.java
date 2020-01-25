package com.library.dto;

import com.library.entity.Publisher;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Publisher entity.
 * 
 * Used for transferring publisher data between layers and in API responses.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Publisher information")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublisherDTO {

    @ApiModelProperty(value = "Unique identifier", example = "1")
    private Long id;

    @ApiModelProperty(value = "Publisher name", example = "Penguin Random House", required = true)
    @NotBlank(message = "Publisher name is required")
    @Size(min = 2, max = 200, message = "Publisher name must be between 2 and 200 characters")
    private String name;

    @ApiModelProperty(value = "Unique publisher code", example = "PRH", required = true)
    @NotBlank(message = "Publisher code is required")
    @Size(min = 2, max = 20, message = "Publisher code must be between 2 and 20 characters")
    @Pattern(regexp = "^[A-Z0-9-]+$", message = "Publisher code must contain only uppercase letters, numbers, and hyphens")
    private String code;

    @ApiModelProperty(value = "Publisher description or history")
    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    @ApiModelProperty(value = "Date company was founded", example = "1927-07-01")
    @Past(message = "Founded date must be in the past")
    private LocalDate foundedDate;

    @ApiModelProperty(value = "Headquarters address")
    @Size(max = 500, message = "Address cannot exceed 500 characters")
    private String address;

    @ApiModelProperty(value = "City", example = "New York")
    @Size(max = 100, message = "City cannot exceed 100 characters")
    private String city;

    @ApiModelProperty(value = "State or province", example = "NY")
    @Size(max = 100, message = "State cannot exceed 100 characters")
    private String state;

    @ApiModelProperty(value = "Country", example = "United States")
    @Size(max = 100, message = "Country cannot exceed 100 characters")
    private String country;

    @ApiModelProperty(value = "Postal/ZIP code", example = "10019")
    @Size(max = 20, message = "Postal code cannot exceed 20 characters")
    private String postalCode;

    @ApiModelProperty(value = "Contact phone number", example = "+1-212-555-0100")
    @Size(max = 30, message = "Phone number cannot exceed 30 characters")
    private String phone;

    @ApiModelProperty(value = "Contact email address", example = "info@penguinrandomhouse.com")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    private String email;

    @ApiModelProperty(value = "Official website URL", example = "https://www.penguinrandomhouse.com")
    @Size(max = 500, message = "Website URL cannot exceed 500 characters")
    private String websiteUrl;

    @ApiModelProperty(value = "Logo image URL")
    @Size(max = 500, message = "Logo URL cannot exceed 500 characters")
    private String logoUrl;

    @ApiModelProperty(value = "Primary genres or specializations", example = "Fiction, Non-Fiction, Children's Books")
    @Size(max = 500, message = "Specialization cannot exceed 500 characters")
    private String specialization;

    @ApiModelProperty(value = "Publisher type", example = "TRADITIONAL")
    private Publisher.PublisherType publisherType;

    @ApiModelProperty(value = "Current status", example = "ACTIVE")
    private Publisher.PublisherStatus status;

    @ApiModelProperty(value = "Additional notes")
    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    private String notes;

    @ApiModelProperty(value = "Number of books from this publisher")
    private Integer bookCount;

    @ApiModelProperty(value = "Years in business")
    private Integer yearsInBusiness;

    @ApiModelProperty(value = "Record creation timestamp")
    private LocalDateTime createdAt;

    @ApiModelProperty(value = "Last update timestamp")
    private LocalDateTime updatedAt;

    /**
     * Returns the full formatted address.
     * 
     * @return formatted address string
     */
    public String getFullAddress() {
        StringBuilder sb = new StringBuilder();
        if (address != null && !address.isBlank()) sb.append(address);
        if (city != null && !city.isBlank()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(city);
        }
        if (state != null && !state.isBlank()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(state);
        }
        if (postalCode != null && !postalCode.isBlank()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(postalCode);
        }
        if (country != null && !country.isBlank()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(country);
        }
        return sb.toString();
    }

    /**
     * Checks if the publisher is currently active.
     * 
     * @return true if status is ACTIVE
     */
    public boolean isActive() {
        return status == Publisher.PublisherStatus.ACTIVE;
    }

    /**
     * Returns a short description for display.
     * 
     * @param maxLength maximum length of the description
     * @return truncated description with ellipsis if needed
     */
    public String getShortDescription(int maxLength) {
        if (description == null || description.length() <= maxLength) {
            return description;
        }
        return description.substring(0, maxLength - 3) + "...";
    }
}
