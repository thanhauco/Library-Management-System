package com.library.dto.auth;

import com.library.dto.UserDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO for JWT authentication response.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "JWT authentication response")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JwtResponse {

    @ApiModelProperty(value = "JWT access token")
    private String accessToken;

    @ApiModelProperty(value = "JWT refresh token")
    private String refreshToken;

    @ApiModelProperty(value = "Token type")
    @Builder.Default
    private String tokenType = "Bearer";

    @ApiModelProperty(value = "Access token expiration time in seconds")
    private Long expiresIn;

    @ApiModelProperty(value = "Token issued at")
    private LocalDateTime issuedAt;

    @ApiModelProperty(value = "Token expires at")
    private LocalDateTime expiresAt;

    @ApiModelProperty(value = "User information")
    private UserDTO user;

    /**
     * Creates a JWT response with tokens and user info.
     */
    public static JwtResponse of(String accessToken, String refreshToken, Long expiresIn, UserDTO user) {
        LocalDateTime now = LocalDateTime.now();
        return JwtResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiresIn))
                .user(user)
                .build();
    }
}
