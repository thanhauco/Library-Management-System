package com.library.service;

import com.library.dto.UserDTO;
import com.library.dto.auth.*;
import com.library.security.CustomUserDetailsService.UserPrincipal;

/**
 * Service interface for authentication operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface AuthService {

    /**
     * Registers a new user.
     * 
     * @param request the registration request
     * @return the created user DTO
     */
    UserDTO register(RegisterRequest request);

    /**
     * Authenticates a user and returns JWT tokens.
     * 
     * @param request the login request
     * @return JWT response with tokens and user info
     */
    JwtResponse login(LoginRequest request);

    /**
     * Refreshes the access token using a refresh token.
     * 
     * @param refreshToken the refresh token
     * @return new JWT response with fresh tokens
     */
    JwtResponse refreshToken(String refreshToken);

    /**
     * Logs out the current user.
     * 
     * @param userId the user ID
     */
    void logout(Long userId);

    /**
     * Changes the password for the current user.
     * 
     * @param userId the user ID
     * @param request the password change request
     */
    void changePassword(Long userId, PasswordChangeRequest request);

    /**
     * Initiates password reset for a user.
     * 
     * @param email the user's email
     */
    void initiatePasswordReset(String email);

    /**
     * Resets password using a reset token.
     * 
     * @param token the reset token
     * @param newPassword the new password
     */
    void resetPassword(String token, String newPassword);

    /**
     * Verifies user email with token.
     * 
     * @param token the verification token
     * @return true if verification successful
     */
    boolean verifyEmail(String token);

    /**
     * Resends email verification.
     * 
     * @param email the user's email
     */
    void resendVerificationEmail(String email);

    /**
     * Gets the current authenticated user.
     * 
     * @return UserDTO of current user
     */
    UserDTO getCurrentUser();

    /**
     * Gets user from the current security context.
     * 
     * @return UserPrincipal of current user
     */
    UserPrincipal getCurrentUserPrincipal();
}
