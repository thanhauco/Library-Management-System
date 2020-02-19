package com.library.dto.auth;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;
import java.time.LocalDate;

/**
 * DTO for user registration requests.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "User registration request")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {

    @ApiModelProperty(value = "Username", required = true, example = "johndoe")
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers, and underscores")
    private String username;

    @ApiModelProperty(value = "Email address", required = true, example = "john.doe@example.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    private String email;

    @ApiModelProperty(value = "Password", required = true, example = "SecureP@ss123")
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
             message = "Password must contain at least one uppercase, one lowercase, one digit, and one special character")
    private String password;

    @ApiModelProperty(value = "Confirm password", required = true)
    @NotBlank(message = "Password confirmation is required")
    private String confirmPassword;

    @ApiModelProperty(value = "First name", required = true, example = "John")
    @NotBlank(message = "First name is required")
    @Size(min = 1, max = 100, message = "First name must be between 1 and 100 characters")
    private String firstName;

    @ApiModelProperty(value = "Last name", required = true, example = "Doe")
    @NotBlank(message = "Last name is required")
    @Size(min = 1, max = 100, message = "Last name must be between 1 and 100 characters")
    private String lastName;

    @ApiModelProperty(value = "Phone number", example = "+1-555-123-4567")
    @Size(max = 30, message = "Phone cannot exceed 30 characters")
    private String phone;

    @ApiModelProperty(value = "Date of birth", example = "1990-01-15")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @ApiModelProperty(value = "Agree to terms and conditions", required = true)
    @AssertTrue(message = "You must agree to the terms and conditions")
    private Boolean agreeToTerms;

    /**
     * Validates that password and confirmPassword match.
     */
    public boolean isPasswordConfirmed() {
        return password != null && password.equals(confirmPassword);
    }
}
