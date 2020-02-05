package com.library.dto;

import com.library.entity.Book;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object for creating a new Book.
 * 
 * Contains all required and optional fields for book creation
 * with validation annotations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Request body for creating a new book")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookCreateDTO {

    @ApiModelProperty(value = "ISBN number (10 or 13 digits)", example = "978-0-13-468599-1", required = true)
    @NotBlank(message = "ISBN is required")
    @Size(min = 10, max = 17, message = "ISBN must be between 10 and 17 characters")
    private String isbn;

    @ApiModelProperty(value = "Book title", example = "Clean Code", required = true)
    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 500, message = "Title must be between 1 and 500 characters")
    private String title;

    @ApiModelProperty(value = "Book subtitle", example = "A Handbook of Agile Software Craftsmanship")
    @Size(max = 500, message = "Subtitle cannot exceed 500 characters")
    private String subtitle;

    @ApiModelProperty(value = "Book description or synopsis")
    @Size(max = 4000, message = "Description cannot exceed 4000 characters")
    private String description;

    @ApiModelProperty(value = "Language of the book", example = "English")
    @NotBlank(message = "Language is required")
    @Size(max = 50, message = "Language cannot exceed 50 characters")
    @Builder.Default
    private String language = "English";

    @ApiModelProperty(value = "Number of pages", example = "464")
    @Min(value = 1, message = "Page count must be at least 1")
    @Max(value = 50000, message = "Page count cannot exceed 50000")
    private Integer pageCount;

    @ApiModelProperty(value = "Publication date", example = "2008-08-01")
    private LocalDate publicationDate;

    @ApiModelProperty(value = "Book edition", example = "1st Edition")
    @Size(max = 50, message = "Edition cannot exceed 50 characters")
    private String edition;

    @ApiModelProperty(value = "Cover image URL")
    @Size(max = 1000, message = "Cover image URL cannot exceed 1000 characters")
    private String coverImageUrl;

    @ApiModelProperty(value = "Book price", example = "49.99")
    @DecimalMin(value = "0.00", message = "Price cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Price must have at most 8 integer digits and 2 decimal places")
    private BigDecimal price;

    @ApiModelProperty(value = "Total copies in library", example = "5")
    @Min(value = 1, message = "Total copies must be at least 1")
    @Builder.Default
    private Integer totalCopies = 1;

    @ApiModelProperty(value = "Physical location in library", example = "Shelf A-12")
    @Size(max = 100, message = "Location cannot exceed 100 characters")
    private String location;

    @ApiModelProperty(value = "Book format", example = "PAPERBACK")
    @Builder.Default
    private Book.BookFormat bookFormat = Book.BookFormat.PAPERBACK;

    @ApiModelProperty(value = "Category ID", example = "1")
    private Long categoryId;

    @ApiModelProperty(value = "Publisher ID", example = "1")
    private Long publisherId;

    @ApiModelProperty(value = "List of author IDs with roles")
    @Builder.Default
    private List<AuthorRoleDTO> authors = new ArrayList<>();

    /**
     * Inner class representing an author with their role for this book.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AuthorRoleDTO {
        
        @ApiModelProperty(value = "Author ID", example = "1", required = true)
        @NotNull(message = "Author ID is required")
        private Long authorId;
        
        @ApiModelProperty(value = "Author's role", example = "PRIMARY_AUTHOR")
        @Builder.Default
        private Book.AuthorRole role = Book.AuthorRole.PRIMARY_AUTHOR;
        
        @ApiModelProperty(value = "Display order", example = "1")
        @Min(value = 1, message = "Order must be at least 1")
        @Builder.Default
        private Integer order = 1;
    }
}
