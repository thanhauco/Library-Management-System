package com.library.dto.auth;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;

/**
 * DTO for login requests.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Login request")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequest {

    @ApiModelProperty(value = "Username or email", required = true, example = "johndoe")
    @NotBlank(message = "Username or email is required")
    @Size(max = 255, message = "Username or email cannot exceed 255 characters")
    private String usernameOrEmail;

    @ApiModelProperty(value = "Password", required = true, example = "SecureP@ss123")
    @NotBlank(message = "Password is required")
    private String password;

    @ApiModelProperty(value = "Remember me flag", example = "true")
    @Builder.Default
    private Boolean rememberMe = false;
}
