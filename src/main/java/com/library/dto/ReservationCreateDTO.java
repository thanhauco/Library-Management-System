package com.library.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;

/**
 * DTO for creating a book reservation.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Request to reserve a book")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationCreateDTO {

    @ApiModelProperty(value = "User ID of the reserver", required = true)
    @NotNull(message = "User ID is required")
    private Long userId;

    @ApiModelProperty(value = "Book ID to reserve", required = true)
    @NotNull(message = "Book ID is required")
    private Long bookId;

    @ApiModelProperty(value = "Notes about the reservation")
    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;
}
