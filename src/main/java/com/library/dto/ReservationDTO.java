package com.library.dto;

import com.library.entity.Reservation;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Reservation entity.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Book reservation information")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationDTO {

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

    @ApiModelProperty(value = "Date/time the reservation was made")
    private LocalDateTime reservationDate;

    @ApiModelProperty(value = "Expiry date for the reservation")
    private LocalDate expiryDate;

    @ApiModelProperty(value = "Date/time user was notified book is ready")
    private LocalDateTime notifiedDate;

    @ApiModelProperty(value = "Deadline to pick up the book")
    private LocalDate pickupDeadline;

    @ApiModelProperty(value = "Current reservation status")
    private Reservation.ReservationStatus status;

    @ApiModelProperty(value = "Position in the queue (1 = next)")
    private Integer queuePosition;

    @ApiModelProperty(value = "Notes about the reservation")
    private String notes;

    @ApiModelProperty(value = "Whether book is ready for pickup")
    private Boolean isReady;

    @ApiModelProperty(value = "Days until expiry or pickup deadline")
    private Long daysUntilExpiry;

    @ApiModelProperty(value = "Reservation creation timestamp")
    private LocalDateTime createdAt;
}
