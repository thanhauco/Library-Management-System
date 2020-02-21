package com.library.controller;

import com.library.dto.UserDTO;
import com.library.dto.auth.*;
import com.library.security.CustomUserDetailsService.UserPrincipal;
import com.library.service.AuthService;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for authentication endpoints.
 * 
 * Provides user registration, login, logout, password management,
 * and token refresh functionality.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/auth")
@Api(tags = "Authentication")
@Validated
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ApiOperation(value = "Register a new user", notes = "Creates a new library member account")
    @ApiResponses({
            @ApiResponse(code = 201, message = "User registered successfully"),
            @ApiResponse(code = 400, message = "Invalid request data or user already exists")
    })
    public ResponseEntity<UserDTO> register(@Valid @RequestBody RegisterRequest request) {
        logger.info("Registration request for: {}", request.getUsername());
        UserDTO user = authService.register(request);
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    @ApiOperation(value = "Authenticate user", notes = "Authenticates user and returns JWT tokens")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Login successful"),
            @ApiResponse(code = 401, message = "Invalid credentials")
    })
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest request) {
        logger.info("Login attempt for: {}", request.getUsernameOrEmail());
        JwtResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    @ApiOperation(value = "Refresh access token", notes = "Uses refresh token to obtain new access token")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Token refreshed successfully"),
            @ApiResponse(code = 400, message = "Invalid refresh token")
    })
    public ResponseEntity<JwtResponse> refreshToken(
            @ApiParam(value = "Refresh token", required = true) 
            @RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        JwtResponse response = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    @ApiOperation(value = "Logout user", notes = "Invalidates the current user session")
    public ResponseEntity<Map<String, String>> logout(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal != null) {
            authService.logout(principal.getId());
        }
        Map<String, String> response = new HashMap<>();
        response.put("message", "Logged out successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/change-password")
    @ApiOperation(value = "Change password", notes = "Changes password for the authenticated user")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Password changed successfully"),
            @ApiResponse(code = 400, message = "Invalid current password or password mismatch")
    })
    public ResponseEntity<Map<String, String>> changePassword(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody PasswordChangeRequest request) {
        authService.changePassword(principal.getId(), request);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Password changed successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    @ApiOperation(value = "Initiate password reset", notes = "Sends password reset email")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @ApiParam(value = "User email", required = true) 
            @RequestBody Map<String, String> request) {
        String email = request.get("email");
        authService.initiatePasswordReset(email);
        Map<String, String> response = new HashMap<>();
        response.put("message", "If the email exists, a password reset link has been sent");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    @ApiOperation(value = "Reset password", notes = "Resets password using the reset token")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Password reset successful"),
            @ApiResponse(code = 400, message = "Invalid or expired token")
    })
    public ResponseEntity<Map<String, String>> resetPassword(
            @RequestBody Map<String, String> request) {
        String token = request.get("token");
        String newPassword = request.get("newPassword");
        authService.resetPassword(token, newPassword);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Password reset successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/verify-email")
    @ApiOperation(value = "Verify email", notes = "Verifies user email using the verification token")
    public ResponseEntity<Map<String, Object>> verifyEmail(
            @ApiParam(value = "Verification token", required = true) 
            @RequestParam String token) {
        boolean verified = authService.verifyEmail(token);
        Map<String, Object> response = new HashMap<>();
        response.put("verified", verified);
        response.put("message", verified ? "Email verified successfully" : "Verification failed");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/resend-verification")
    @ApiOperation(value = "Resend verification email", notes = "Resends the email verification link")
    public ResponseEntity<Map<String, String>> resendVerification(
            @RequestBody Map<String, String> request) {
        String email = request.get("email");
        authService.resendVerificationEmail(email);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Verification email sent");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    @ApiOperation(value = "Get current user", notes = "Returns the currently authenticated user")
    public ResponseEntity<UserDTO> getCurrentUser() {
        UserDTO user = authService.getCurrentUser();
        return ResponseEntity.ok(user);
    }

    @GetMapping("/check-username")
    @ApiOperation(value = "Check username availability")
    public ResponseEntity<Map<String, Boolean>> checkUsername(
            @ApiParam(value = "Username to check", required = true) 
            @RequestParam String username) {
        boolean available = !authService.getCurrentUser().getUsername().equals(username);
        Map<String, Boolean> response = new HashMap<>();
        response.put("available", available);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-email")
    @ApiOperation(value = "Check email availability")
    public ResponseEntity<Map<String, Boolean>> checkEmail(
            @ApiParam(value = "Email to check", required = true) 
            @RequestParam String email) {
        boolean available = !authService.getCurrentUser().getEmail().equals(email);
        Map<String, Boolean> response = new HashMap<>();
        response.put("available", available);
        return ResponseEntity.ok(response);
    }
}
