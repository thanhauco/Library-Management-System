package com.library.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Author entity.
 * 
 * Used for transferring author data between layers and in API responses.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Author information")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthorDTO {

    @ApiModelProperty(value = "Unique identifier", example = "1")
    private Long id;

    @ApiModelProperty(value = "First name", example = "Robert", required = true)
    @NotBlank(message = "First name is required")
    @Size(min = 1, max = 100, message = "First name must be between 1 and 100 characters")
    private String firstName;

    @ApiModelProperty(value = "Last name", example = "Martin", required = true)
    @NotBlank(message = "Last name is required")
    @Size(min = 1, max = 100, message = "Last name must be between 1 and 100 characters")
    private String lastName;

    @ApiModelProperty(value = "Pen name or pseudonym", example = "Uncle Bob")
    @Size(max = 200, message = "Pen name cannot exceed 200 characters")
    private String penName;

    @ApiModelProperty(value = "Email address", example = "robert.martin@cleancode.com")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    private String email;

    @ApiModelProperty(value = "Author biography")
    @Size(max = 4000, message = "Biography cannot exceed 4000 characters")
    private String biography;

    @ApiModelProperty(value = "Date of birth", example = "1952-12-05")
    @Past(message = "Birth date must be in the past")
    private LocalDate birthDate;

    @ApiModelProperty(value = "Date of death (if deceased)", example = "null")
    private LocalDate deathDate;

    @ApiModelProperty(value = "Nationality or country of origin", example = "American")
    @Size(max = 100, message = "Nationality cannot exceed 100 characters")
    private String nationality;

    @ApiModelProperty(value = "Profile image URL")
    @Size(max = 1000, message = "Image URL cannot exceed 1000 characters")
    private String imageUrl;

    @ApiModelProperty(value = "Official website URL")
    @Size(max = 500, message = "Website URL cannot exceed 500 characters")
    private String websiteUrl;

    @ApiModelProperty(value = "Twitter/X handle", example = "@unclebobmartin")
    @Size(max = 100, message = "Twitter handle cannot exceed 100 characters")
    private String twitterHandle;

    @ApiModelProperty(value = "Primary genre or subject area", example = "Software Engineering")
    @Size(max = 100, message = "Primary genre cannot exceed 100 characters")
    private String primaryGenre;

    @ApiModelProperty(value = "Awards and recognitions")
    @Size(max = 2000, message = "Awards cannot exceed 2000 characters")
    private String awards;

    @ApiModelProperty(value = "Number of books by this author")
    private Integer bookCount;

    @ApiModelProperty(value = "Record creation timestamp")
    private LocalDateTime createdAt;

    @ApiModelProperty(value = "Last update timestamp")
    private LocalDateTime updatedAt;

    /**
     * Returns the full name of the author.
     * 
     * @return concatenated first and last name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Returns the display name (pen name if available, otherwise full name).
     * 
     * @return the name to display for this author
     */
    public String getDisplayName() {
        if (penName != null && !penName.isBlank()) {
            return penName;
        }
        return getFullName();
    }

    /**
     * Checks if the author is deceased.
     * 
     * @return true if the author has a death date set
     */
    public boolean isDeceased() {
        return deathDate != null;
    }

    /**
     * Calculates the author's current age or age at death.
     * 
     * @return age in years, or null if birth date is not set
     */
    public Integer getAge() {
        if (birthDate == null) {
            return null;
        }
        LocalDate endDate = deathDate != null ? deathDate : LocalDate.now();
        return endDate.getYear() - birthDate.getYear();
    }

    /**
     * Returns a formatted name with life dates (e.g., "John Doe (1920-2000)").
     * 
     * @return formatted name with dates
     */
    public String getNameWithDates() {
        StringBuilder sb = new StringBuilder(getFullName());
        if (birthDate != null) {
            sb.append(" (").append(birthDate.getYear());
            if (deathDate != null) {
                sb.append("-").append(deathDate.getYear());
            } else {
                sb.append("-present");
            }
            sb.append(")");
        }
        return sb.toString();
    }
}
