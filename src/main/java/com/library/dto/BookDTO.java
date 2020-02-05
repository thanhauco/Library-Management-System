package com.library.dto;

import com.library.entity.Book;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object for Book entity.
 * 
 * Used for transferring book data between layers and in API responses.
 * Contains all book attributes including related entity information.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Book information")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookDTO {

    @ApiModelProperty(value = "Unique identifier", example = "1")
    private Long id;

    @ApiModelProperty(value = "ISBN number", example = "978-0-13-468599-1", required = true)
    private String isbn;

    @ApiModelProperty(value = "Book title", example = "Clean Code", required = true)
    private String title;

    @ApiModelProperty(value = "Book subtitle", example = "A Handbook of Agile Software Craftsmanship")
    private String subtitle;

    @ApiModelProperty(value = "Book description or synopsis")
    private String description;

    @ApiModelProperty(value = "Language of the book", example = "English")
    private String language;

    @ApiModelProperty(value = "Number of pages", example = "464")
    private Integer pageCount;

    @ApiModelProperty(value = "Publication date", example = "2008-08-01")
    private LocalDate publicationDate;

    @ApiModelProperty(value = "Book edition", example = "1st Edition")
    private String edition;

    @ApiModelProperty(value = "Cover image URL")
    private String coverImageUrl;

    @ApiModelProperty(value = "Book price", example = "49.99")
    private BigDecimal price;

    @ApiModelProperty(value = "Total copies in library", example = "5")
    private Integer totalCopies;

    @ApiModelProperty(value = "Available copies for borrowing", example = "3")
    private Integer availableCopies;

    @ApiModelProperty(value = "Physical location in library", example = "Shelf A-12")
    private String location;

    @ApiModelProperty(value = "Book format", example = "PAPERBACK")
    private Book.BookFormat bookFormat;

    @ApiModelProperty(value = "Current status", example = "AVAILABLE")
    private Book.BookStatus status;

    @ApiModelProperty(value = "Whether the book is available for borrowing")
    private Boolean isAvailable;

    @ApiModelProperty(value = "Category information")
    private CategoryDTO category;

    @ApiModelProperty(value = "Publisher information")
    private PublisherDTO publisher;

    @ApiModelProperty(value = "List of authors")
    @Builder.Default
    private List<AuthorDTO> authors = new ArrayList<>();

    @ApiModelProperty(value = "Record creation timestamp")
    private LocalDateTime createdAt;

    @ApiModelProperty(value = "Last update timestamp")
    private LocalDateTime updatedAt;

    @ApiModelProperty(value = "User who created the record")
    private String createdBy;

    @ApiModelProperty(value = "User who last updated the record")
    private String updatedBy;

    /**
     * Returns a formatted title including subtitle if present.
     * 
     * @return full title with subtitle
     */
    public String getFullTitle() {
        if (subtitle != null && !subtitle.isBlank()) {
            return title + ": " + subtitle;
        }
        return title;
    }

    /**
     * Returns the primary author's name or "Unknown" if no authors.
     * 
     * @return primary author name
     */
    public String getPrimaryAuthorName() {
        if (authors == null || authors.isEmpty()) {
            return "Unknown Author";
        }
        return authors.get(0).getFullName();
    }

    /**
     * Returns all author names as a comma-separated string.
     * 
     * @return formatted author names
     */
    public String getAuthorsFormatted() {
        if (authors == null || authors.isEmpty()) {
            return "Unknown Author";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < authors.size(); i++) {
            if (i > 0) {
                if (i == authors.size() - 1) {
                    sb.append(" & ");
                } else {
                    sb.append(", ");
                }
            }
            sb.append(authors.get(i).getFullName());
        }
        return sb.toString();
    }

    /**
     * Checks if the book is currently available.
     * 
     * @return true if available copies > 0 and status is AVAILABLE
     */
    public Boolean getIsAvailable() {
        if (isAvailable != null) {
            return isAvailable;
        }
        return availableCopies != null && availableCopies > 0 
               && status == Book.BookStatus.AVAILABLE;
    }
}
