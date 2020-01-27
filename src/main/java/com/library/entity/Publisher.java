package com.library.entity;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a book publisher in the library system.
 * 
 * Publishers are companies or organizations that produce and
 * distribute books. Each book is published by a single publisher.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Entity
@Table(name = "publishers", indexes = {
        @Index(name = "idx_publisher_name", columnList = "name"),
        @Index(name = "idx_publisher_code", columnList = "code", unique = true),
        @Index(name = "idx_publisher_country", columnList = "country")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Publisher extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * The official name of the publisher.
     */
    @NotBlank(message = "Publisher name is required")
    @Size(min = 2, max = 200, message = "Publisher name must be between 2 and 200 characters")
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * Unique code or abbreviation for the publisher.
     */
    @NotBlank(message = "Publisher code is required")
    @Size(min = 2, max = 20, message = "Publisher code must be between 2 and 20 characters")
    @Pattern(regexp = "^[A-Z0-9-]+$", message = "Publisher code must contain only uppercase letters, numbers, and hyphens")
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    /**
     * Description or brief history of the publisher.
     */
    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    @Column(name = "description", length = 2000)
    private String description;

    /**
     * Date when the publishing company was founded.
     */
    @Past(message = "Founded date must be in the past")
    @Column(name = "founded_date")
    private LocalDate foundedDate;

    /**
     * Headquarters address of the publisher.
     */
    @Size(max = 500, message = "Address cannot exceed 500 characters")
    @Column(name = "address", length = 500)
    private String address;

    /**
     * City where the publisher is located.
     */
    @Size(max = 100, message = "City cannot exceed 100 characters")
    @Column(name = "city", length = 100)
    private String city;

    /**
     * State or province of the publisher.
     */
    @Size(max = 100, message = "State cannot exceed 100 characters")
    @Column(name = "state", length = 100)
    private String state;

    /**
     * Country where the publisher is headquartered.
     */
    @Size(max = 100, message = "Country cannot exceed 100 characters")
    @Column(name = "country", length = 100)
    private String country;

    /**
     * Postal/ZIP code of the publisher's address.
     */
    @Size(max = 20, message = "Postal code cannot exceed 20 characters")
    @Column(name = "postal_code", length = 20)
    private String postalCode;

    /**
     * Contact phone number.
     */
    @Size(max = 30, message = "Phone number cannot exceed 30 characters")
    @Column(name = "phone", length = 30)
    private String phone;

    /**
     * Contact email address.
     */
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    @Column(name = "email", length = 255)
    private String email;

    /**
     * Official website URL.
     */
    @Size(max = 500, message = "Website URL cannot exceed 500 characters")
    @Column(name = "website_url", length = 500)
    private String websiteUrl;

    /**
     * URL to the publisher's logo image.
     */
    @Size(max = 500, message = "Logo URL cannot exceed 500 characters")
    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    /**
     * Primary genres or subject areas this publisher focuses on.
     */
    @Size(max = 500, message = "Specialization cannot exceed 500 characters")
    @Column(name = "specialization", length = 500)
    private String specialization;

    /**
     * Type of publisher (e.g., TRADITIONAL, SELF_PUBLISHING, ACADEMIC).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "publisher_type", length = 30)
    @Builder.Default
    private PublisherType publisherType = PublisherType.TRADITIONAL;

    /**
     * Status of the publisher.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private PublisherStatus status = PublisherStatus.ACTIVE;

    /**
     * Additional notes or information about the publisher.
     */
    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    @Column(name = "notes", length = 1000)
    private String notes;

    /**
     * Books published by this publisher.
     */
    @OneToMany(mappedBy = "publisher", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Book> books = new ArrayList<>();

    /**
     * Returns the full address as a formatted string.
     * 
     * @return formatted address
     */
    public String getFullAddress() {
        StringBuilder sb = new StringBuilder();
        if (address != null) sb.append(address);
        if (city != null) sb.append(", ").append(city);
        if (state != null) sb.append(", ").append(state);
        if (postalCode != null) sb.append(" ").append(postalCode);
        if (country != null) sb.append(", ").append(country);
        return sb.toString().replaceFirst("^, ", "");
    }

    /**
     * Returns the number of books from this publisher.
     * 
     * @return count of books
     */
    public int getBookCount() {
        return books != null ? books.size() : 0;
    }

    /**
     * Calculates the age of the publishing company in years.
     * 
     * @return years since founding, or null if founded date is not set
     */
    public Integer getYearsInBusiness() {
        if (foundedDate == null) {
            return null;
        }
        return LocalDate.now().getYear() - foundedDate.getYear();
    }

    /**
     * Checks if the publisher is currently active.
     * 
     * @return true if status is ACTIVE
     */
    public boolean isActive() {
        return status == PublisherStatus.ACTIVE;
    }

    /**
     * Publisher type enumeration.
     */
    public enum PublisherType {
        TRADITIONAL,
        SELF_PUBLISHING,
        ACADEMIC,
        UNIVERSITY_PRESS,
        SMALL_PRESS,
        DIGITAL_ONLY,
        HYBRID
    }

    /**
     * Publisher status enumeration.
     */
    public enum PublisherStatus {
        ACTIVE,
        INACTIVE,
        MERGED,
        DEFUNCT,
        SUSPENDED
    }

    @Override
    public String toString() {
        return String.format("Publisher[id=%d, name='%s', code='%s']", getId(), name, code);
    }
}
