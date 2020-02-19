package com.library.service.impl;

import com.library.dto.UserDTO;
import com.library.dto.auth.*;
import com.library.entity.Role;
import com.library.entity.User;
import com.library.exception.BadRequestException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.UserMapper;
import com.library.repository.RoleRepository;
import com.library.repository.UserRepository;
import com.library.security.CustomUserDetailsService;
import com.library.security.CustomUserDetailsService.UserPrincipal;
import com.library.security.JwtTokenProvider;
import com.library.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implementation of AuthService for authentication operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final UserMapper userMapper;
    private final CustomUserDetailsService userDetailsService;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                          UserRepository userRepository,
                          RoleRepository roleRepository,
                          PasswordEncoder passwordEncoder,
                          JwtTokenProvider tokenProvider,
                          UserMapper userMapper,
                          CustomUserDetailsService userDetailsService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.userMapper = userMapper;
        this.userDetailsService = userDetailsService;
    }

    @Override
    public UserDTO register(RegisterRequest request) {
        logger.info("Registering new user: {}", request.getUsername());

        if (!request.isPasswordConfirmed()) {
            throw new BadRequestException("Passwords do not match");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username is already taken");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .dateOfBirth(request.getDateOfBirth())
                .userType(User.UserType.MEMBER)
                .status(User.UserStatus.PENDING)
                .emailVerified(false)
                .build();

        // Assign default member role
        Role memberRole = roleRepository.findByName(Role.ROLE_MEMBER)
                .orElseGet(() -> createDefaultMemberRole());
        user.addRole(memberRole);

        // Generate email verification token
        String verificationToken = UUID.randomUUID().toString();
        user.setEmailVerificationToken(verificationToken, 24);

        // Generate member ID
        user.setMemberId(generateMemberId());

        User savedUser = userRepository.save(user);
        logger.info("User registered successfully: {}", savedUser.getUsername());

        // TODO: Send verification email

        return userMapper.toDTO(savedUser);
    }

    @Override
    public JwtResponse login(LoginRequest request) {
        logger.info("Login attempt for: {}", request.getUsernameOrEmail());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsernameOrEmail(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        
        String accessToken = tokenProvider.generateAccessToken(authentication);
        String refreshToken = tokenProvider.generateRefreshToken(userPrincipal.getUsername());

        // Update last login info
        User user = userRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userPrincipal.getId()));
        user.recordSuccessfulLogin("127.0.0.1"); // TODO: Get actual IP
        userRepository.save(user);

        UserDTO userDTO = userMapper.toDTO(user);

        logger.info("User logged in successfully: {}", userPrincipal.getUsername());
        return JwtResponse.of(accessToken, refreshToken, 
                tokenProvider.getAccessTokenExpirationInSeconds(), userDTO);
    }

    @Override
    public JwtResponse refreshToken(String refreshToken) {
        if (!tokenProvider.validateToken(refreshToken)) {
            throw new BadRequestException("Invalid or expired refresh token");
        }

        if (!tokenProvider.isRefreshToken(refreshToken)) {
            throw new BadRequestException("Token is not a refresh token");
        }

        String username = tokenProvider.getUsernameFromToken(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        String newAccessToken = tokenProvider.generateAccessToken(username);
        String newRefreshToken = tokenProvider.generateRefreshToken(username);

        UserDTO userDTO = userMapper.toDTO(user);

        return JwtResponse.of(newAccessToken, newRefreshToken, 
                tokenProvider.getAccessTokenExpirationInSeconds(), userDTO);
    }

    @Override
    public void logout(Long userId) {
        logger.info("Logging out user: {}", userId);
        SecurityContextHolder.clearContext();
        // TODO: Add token to blacklist if implementing token revocation
    }

    @Override
    public void changePassword(Long userId, PasswordChangeRequest request) {
        if (!request.isPasswordConfirmed()) {
            throw new BadRequestException("Passwords do not match");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        
        logger.info("Password changed for user: {}", user.getUsername());
    }

    @Override
    public void initiatePasswordReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        String resetToken = UUID.randomUUID().toString();
        user.setPasswordResetToken(resetToken, 1); // 1 hour expiry
        userRepository.save(user);

        // TODO: Send password reset email
        logger.info("Password reset initiated for: {}", email);
    }

    @Override
    public void resetPassword(String token, String newPassword) {
        User user = userRepository.findByPasswordResetToken(token)
                .orElseThrow(() -> new BadRequestException("Invalid or expired reset token"));

        if (user.getPasswordResetExpiry() == null || 
            user.getPasswordResetExpiry().isBefore(java.time.LocalDateTime.now())) {
            throw new BadRequestException("Reset token has expired");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.clearPasswordResetToken();
        userRepository.save(user);

        logger.info("Password reset completed for: {}", user.getEmail());
    }

    @Override
    public boolean verifyEmail(String token) {
        User user = userRepository.findByEmailVerificationToken(token)
                .orElseThrow(() -> new BadRequestException("Invalid verification token"));

        boolean verified = user.verifyEmail(token);
        if (verified) {
            userRepository.save(user);
            logger.info("Email verified for: {}", user.getEmail());
        }
        return verified;
    }

    @Override
    public void resendVerificationEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        if (user.getEmailVerified()) {
            throw new BadRequestException("Email is already verified");
        }

        String verificationToken = UUID.randomUUID().toString();
        user.setEmailVerificationToken(verificationToken, 24);
        userRepository.save(user);

        // TODO: Send verification email
        logger.info("Verification email resent to: {}", email);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO getCurrentUser() {
        UserPrincipal principal = getCurrentUserPrincipal();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", principal.getId()));
        return userMapper.toDTO(user);
    }

    @Override
    public UserPrincipal getCurrentUserPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BadRequestException("User not authenticated");
        }
        return (UserPrincipal) authentication.getPrincipal();
    }

    private Role createDefaultMemberRole() {
        Role memberRole = Role.builder()
                .name(Role.ROLE_MEMBER)
                .displayName("Library Member")
                .description("Standard library member with borrowing privileges")
                .isDefault(true)
                .hierarchyLevel(1)
                .build();
        return roleRepository.save(memberRole);
    }

    private String generateMemberId() {
        String prefix = "LIB";
        long count = userRepository.count();
        return String.format("%s%08d", prefix, count + 1);
    }
}
// Fix: Validate password strength
