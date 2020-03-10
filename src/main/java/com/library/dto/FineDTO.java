package com.library.dto;

import com.library.entity.Fine;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Fine entity.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Fine/penalty information")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FineDTO {

    @ApiModelProperty(value = "Unique identifier")
    private Long id;

    @ApiModelProperty(value = "User ID")
    private Long userId;

    @ApiModelProperty(value = "Username")
    private String username;

    @ApiModelProperty(value = "User full name")
    private String userFullName;

    @ApiModelProperty(value = "Related loan ID")
    private Long loanId;

    @ApiModelProperty(value = "Book title (if related to a loan)")
    private String bookTitle;

    @ApiModelProperty(value = "Total fine amount")
    private BigDecimal amount;

    @ApiModelProperty(value = "Amount already paid")
    private BigDecimal amountPaid;

    @ApiModelProperty(value = "Amount waived")
    private BigDecimal waivedAmount;

    @ApiModelProperty(value = "Outstanding balance")
    private BigDecimal outstandingBalance;

    @ApiModelProperty(value = "Type of fine")
    private Fine.FineType fineType;

    @ApiModelProperty(value = "Fine status")
    private Fine.FineStatus status;

    @ApiModelProperty(value = "Description of the fine")
    private String description;

    @ApiModelProperty(value = "Due date for payment")
    private LocalDate dueDate;

    @ApiModelProperty(value = "Date the fine was paid")
    private LocalDateTime paidDate;

    @ApiModelProperty(value = "Payment method used")
    private String paymentMethod;

    @ApiModelProperty(value = "Transaction reference")
    private String transactionReference;

    @ApiModelProperty(value = "Reason for waiver (if waived)")
    private String waiverReason;

    @ApiModelProperty(value = "Staff who waived the fine")
    private String waivedByUsername;

    @ApiModelProperty(value = "Date the fine was waived")
    private LocalDateTime waivedDate;

    @ApiModelProperty(value = "Whether fine is fully paid")
    private Boolean isFullyPaid;

    @ApiModelProperty(value = "Whether fine is overdue")
    private Boolean isOverdue;

    @ApiModelProperty(value = "Fine creation timestamp")
    private LocalDateTime createdAt;
}
