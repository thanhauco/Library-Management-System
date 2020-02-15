package com.library.dto;

import com.library.entity.User;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Data Transfer Object for User entity.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "User information")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {

    @ApiModelProperty(value = "Unique identifier")
    private Long id;

    @ApiModelProperty(value = "Username", required = true)
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50)
    @Pattern(regexp = "^[a-zA-Z0-9_]+$")
    private String username;

    @ApiModelProperty(value = "Email address", required = true)
    @NotBlank(message = "Email is required")
    @Email
    private String email;

    @ApiModelProperty(value = "First name", required = true)
    @NotBlank(message = "First name is required")
    @Size(min = 1, max = 100)
    private String firstName;

    @ApiModelProperty(value = "Last name", required = true)
    @NotBlank(message = "Last name is required")
    @Size(min = 1, max = 100)
    private String lastName;

    @ApiModelProperty(value = "Phone number")
    private String phone;

    @ApiModelProperty(value = "Date of birth")
    private LocalDate dateOfBirth;

    @ApiModelProperty(value = "Address")
    private String address;

    @ApiModelProperty(value = "City")
    private String city;

    @ApiModelProperty(value = "State")
    private String state;

    @ApiModelProperty(value = "Country")
    private String country;

    @ApiModelProperty(value = "Postal code")
    private String postalCode;

    @ApiModelProperty(value = "Profile image URL")
    private String profileImageUrl;

    @ApiModelProperty(value = "User type")
    private User.UserType userType;

    @ApiModelProperty(value = "Account status")
    private User.UserStatus status;

    @ApiModelProperty(value = "Whether email is verified")
    private Boolean emailVerified;

    @ApiModelProperty(value = "Last login timestamp")
    private LocalDateTime lastLoginAt;

    @ApiModelProperty(value = "Maximum books user can borrow")
    private Integer maxBorrowableBooks;

    @ApiModelProperty(value = "Membership expiry date")
    private LocalDate membershipExpiryDate;

    @ApiModelProperty(value = "Library member ID")
    private String memberId;

    @ApiModelProperty(value = "User roles")
    @Builder.Default
    private Set<String> roles = new HashSet<>();

    @ApiModelProperty(value = "Record creation timestamp")
    private LocalDateTime createdAt;

    @ApiModelProperty(value = "Last update timestamp")
    private LocalDateTime updatedAt;

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public boolean isAccountActive() {
        return status == User.UserStatus.ACTIVE;
    }
}
