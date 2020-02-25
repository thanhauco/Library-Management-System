package com.library.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;
import java.time.LocalDate;

/**
 * DTO for creating a new loan (borrowing a book).
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Request to borrow a book")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanCreateDTO {

    @ApiModelProperty(value = "User ID of the borrower", required = true)
    @NotNull(message = "User ID is required")
    private Long userId;

    @ApiModelProperty(value = "Book ID to borrow", required = true)
    @NotNull(message = "Book ID is required")
    private Long bookId;

    @ApiModelProperty(value = "Custom borrow date (defaults to today)")
    private LocalDate borrowDate;

    @ApiModelProperty(value = "Custom due date (defaults to borrow date + loan period)")
    @Future(message = "Due date must be in the future")
    private LocalDate dueDate;

    @ApiModelProperty(value = "Notes about the loan")
    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;
}
