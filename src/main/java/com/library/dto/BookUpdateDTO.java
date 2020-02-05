package com.library.dto;

import com.library.entity.Book;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Data Transfer Object for updating an existing Book.
 * 
 * All fields are optional - only provided fields will be updated.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Request body for updating an existing book")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookUpdateDTO {

    @ApiModelProperty(value = "ISBN number (cannot be changed if books are borrowed)")
    @Size(min = 10, max = 17, message = "ISBN must be between 10 and 17 characters")
    private String isbn;

    @ApiModelProperty(value = "Book title", example = "Clean Code")
    @Size(min = 1, max = 500, message = "Title must be between 1 and 500 characters")
    private String title;

    @ApiModelProperty(value = "Book subtitle")
    @Size(max = 500, message = "Subtitle cannot exceed 500 characters")
    private String subtitle;

    @ApiModelProperty(value = "Book description or synopsis")
    @Size(max = 4000, message = "Description cannot exceed 4000 characters")
    private String description;

    @ApiModelProperty(value = "Language of the book")
    @Size(max = 50, message = "Language cannot exceed 50 characters")
    private String language;

    @ApiModelProperty(value = "Number of pages")
    @Min(value = 1, message = "Page count must be at least 1")
    @Max(value = 50000, message = "Page count cannot exceed 50000")
    private Integer pageCount;

    @ApiModelProperty(value = "Publication date")
    private LocalDate publicationDate;

    @ApiModelProperty(value = "Book edition")
    @Size(max = 50, message = "Edition cannot exceed 50 characters")
    private String edition;

    @ApiModelProperty(value = "Cover image URL")
    @Size(max = 1000, message = "Cover image URL cannot exceed 1000 characters")
    private String coverImageUrl;

    @ApiModelProperty(value = "Book price")
    @DecimalMin(value = "0.00", message = "Price cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Price must have at most 8 integer digits and 2 decimal places")
    private BigDecimal price;

    @ApiModelProperty(value = "Total copies in library")
    @Min(value = 0, message = "Total copies cannot be negative")
    private Integer totalCopies;

    @ApiModelProperty(value = "Available copies for borrowing")
    @Min(value = 0, message = "Available copies cannot be negative")
    private Integer availableCopies;

    @ApiModelProperty(value = "Physical location in library")
    @Size(max = 100, message = "Location cannot exceed 100 characters")
    private String location;

    @ApiModelProperty(value = "Book format")
    private Book.BookFormat bookFormat;

    @ApiModelProperty(value = "Current status")
    private Book.BookStatus status;

    @ApiModelProperty(value = "Category ID")
    private Long categoryId;

    @ApiModelProperty(value = "Publisher ID")
    private Long publisherId;

    @ApiModelProperty(value = "List of author IDs with roles (replaces existing authors)")
    private List<BookCreateDTO.AuthorRoleDTO> authors;

    /**
     * Checks if any field has been provided for update.
     * 
     * @return true if at least one field is non-null
     */
    public boolean hasUpdates() {
        return isbn != null || title != null || subtitle != null || 
               description != null || language != null || pageCount != null ||
               publicationDate != null || edition != null || coverImageUrl != null ||
               price != null || totalCopies != null || availableCopies != null ||
               location != null || bookFormat != null || status != null ||
               categoryId != null || publisherId != null || authors != null;
    }

    /**
     * Validates that available copies doesn't exceed total copies.
     * 
     * @return true if the update is valid
     */
    public boolean isValid() {
        if (totalCopies != null && availableCopies != null) {
            return availableCopies <= totalCopies;
        }
        return true;
    }
}
