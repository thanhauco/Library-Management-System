package com.library.dto.auth;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;

/**
 * DTO for password change requests.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Password change request")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasswordChangeRequest {

    @ApiModelProperty(value = "Current password", required = true)
    @NotBlank(message = "Current password is required")
    private String currentPassword;

    @ApiModelProperty(value = "New password", required = true)
    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 100, message = "New password must be between 8 and 100 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
             message = "Password must contain at least one uppercase, one lowercase, one digit, and one special character")
    private String newPassword;

    @ApiModelProperty(value = "Confirm new password", required = true)
    @NotBlank(message = "Password confirmation is required")
    private String confirmNewPassword;

    public boolean isPasswordConfirmed() {
        return newPassword != null && newPassword.equals(confirmNewPassword);
    }
}
