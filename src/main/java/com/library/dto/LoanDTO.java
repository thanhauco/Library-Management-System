package com.library.dto;

import com.library.entity.Loan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Loan entity.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Loan/Borrowing information")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanDTO {

    @ApiModelProperty(value = "Unique identifier")
    private Long id;

    @ApiModelProperty(value = "User ID")
    private Long userId;

    @ApiModelProperty(value = "Username")
    private String username;

    @ApiModelProperty(value = "User full name")
    private String userFullName;

    @ApiModelProperty(value = "Book ID")
    private Long bookId;

    @ApiModelProperty(value = "Book ISBN")
    private String bookIsbn;

    @ApiModelProperty(value = "Book title")
    private String bookTitle;

    @ApiModelProperty(value = "Date the book was borrowed")
    private LocalDate borrowDate;

    @ApiModelProperty(value = "Due date for return")
    private LocalDate dueDate;

    @ApiModelProperty(value = "Actual return date")
    private LocalDate returnDate;

    @ApiModelProperty(value = "Original due date before renewals")
    private LocalDate originalDueDate;

    @ApiModelProperty(value = "Current loan status")
    private Loan.LoanStatus status;

    @ApiModelProperty(value = "Number of times renewed")
    private Integer renewalCount;

    @ApiModelProperty(value = "Maximum allowed renewals")
    private Integer maxRenewals;

    @ApiModelProperty(value = "Fine amount if overdue")
    private BigDecimal fineAmount;

    @ApiModelProperty(value = "Whether fine has been paid")
    private Boolean finePaid;

    @ApiModelProperty(value = "Notes about the loan")
    private String notes;

    @ApiModelProperty(value = "Staff who issued the loan")
    private String issuedByUsername;

    @ApiModelProperty(value = "Staff who processed the return")
    private String returnedToUsername;

    @ApiModelProperty(value = "Loan creation timestamp")
    private LocalDateTime createdAt;

    @ApiModelProperty(value = "Days until due (negative if overdue)")
    private Long daysUntilDue;

    @ApiModelProperty(value = "Whether the loan is overdue")
    private Boolean isOverdue;

    @ApiModelProperty(value = "Whether the loan can be renewed")
    private Boolean canRenew;
}
