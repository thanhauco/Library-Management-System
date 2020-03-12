package com.library.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;
import java.math.BigDecimal;

/**
 * DTO for recording a fine payment.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Request to pay a fine")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinePaymentDTO {

    @ApiModelProperty(value = "Fine ID", required = true)
    @NotNull(message = "Fine ID is required")
    private Long fineId;

    @ApiModelProperty(value = "Payment amount", required = true)
    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.01", message = "Payment amount must be at least 0.01")
    private BigDecimal amount;

    @ApiModelProperty(value = "Payment method", required = true)
    @NotBlank(message = "Payment method is required")
    @Size(max = 50, message = "Payment method cannot exceed 50 characters")
    private String paymentMethod;

    @ApiModelProperty(value = "Transaction reference")
    @Size(max = 100, message = "Transaction reference cannot exceed 100 characters")
    private String transactionReference;

    @ApiModelProperty(value = "Notes about the payment")
    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;
}
