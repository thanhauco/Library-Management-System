package com.library.entity;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * User entity representing library system users.
 * 
 * Supports different user types including members, librarians, and administrators.
 * Contains authentication credentials and profile information.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_user_email", columnList = "email", unique = true),
        @Index(name = "idx_user_username", columnList = "username", unique = true),
        @Index(name = "idx_user_status", columnList = "status"),
        @Index(name = "idx_user_type", columnList = "user_type")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers, and underscores")
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 255, message = "Password must be at least 8 characters")
    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @NotBlank(message = "First name is required")
    @Size(min = 1, max = 100, message = "First name must be between 1 and 100 characters")
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 1, max = 100, message = "Last name must be between 1 and 100 characters")
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Size(max = 30, message = "Phone cannot exceed 30 characters")
    @Column(name = "phone", length = 30)
    private String phone;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Size(max = 500, message = "Address cannot exceed 500 characters")
    @Column(name = "address", length = 500)
    private String address;

    @Size(max = 100, message = "City cannot exceed 100 characters")
    @Column(name = "city", length = 100)
    private String city;

    @Size(max = 100, message = "State cannot exceed 100 characters")
    @Column(name = "state", length = 100)
    private String state;

    @Size(max = 100, message = "Country cannot exceed 100 characters")
    @Column(name = "country", length = 100)
    private String country;

    @Size(max = 20, message = "Postal code cannot exceed 20 characters")
    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Size(max = 500, message = "Profile image URL cannot exceed 500 characters")
    @Column(name = "profile_image_url", length = 500)
    private String profileImageUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", nullable = false, length = 20)
    @Builder.Default
    private UserType userType = UserType.MEMBER;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private UserStatus status = UserStatus.PENDING;

    @Column(name = "email_verified")
    @Builder.Default
    private Boolean emailVerified = false;

    @Size(max = 255, message = "Email verification token cannot exceed 255 characters")
    @Column(name = "email_verification_token", length = 255)
    private String emailVerificationToken;

    @Column(name = "email_verification_expiry")
    private LocalDateTime emailVerificationExpiry;

    @Size(max = 255, message = "Password reset token cannot exceed 255 characters")
    @Column(name = "password_reset_token", length = 255)
    private String passwordResetToken;

    @Column(name = "password_reset_expiry")
    private LocalDateTime passwordResetExpiry;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Size(max = 50, message = "Last login IP cannot exceed 50 characters")
    @Column(name = "last_login_ip", length = 50)
    private String lastLoginIp;

    @Column(name = "failed_login_attempts")
    @Builder.Default
    private Integer failedLoginAttempts = 0;

    @Column(name = "account_locked_until")
    private LocalDateTime accountLockedUntil;

    @Column(name = "max_borrowable_books")
    @Builder.Default
    private Integer maxBorrowableBooks = 5;

    @Column(name = "membership_expiry_date")
    private LocalDate membershipExpiryDate;

    @Size(max = 50, message = "Member ID cannot exceed 50 characters")
    @Column(name = "member_id", unique = true, length = 50)
    private String memberId;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    @Column(name = "notes", length = 1000)
    private String notes;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    /**
     * User types in the library system.
     */
    public enum UserType {
        MEMBER("Library Member"),
        LIBRARIAN("Librarian Staff"),
        ADMIN("System Administrator"),
        GUEST("Guest User");

        private final String displayName;

        UserType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * User account statuses.
     */
    public enum UserStatus {
        PENDING("Pending Verification"),
        ACTIVE("Active"),
        SUSPENDED("Suspended"),
        LOCKED("Locked"),
        EXPIRED("Expired"),
        DEACTIVATED("Deactivated");

        private final String displayName;

        UserStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // ===========================
    // Business Logic Methods
    // ===========================

    /**
     * Returns the full name of the user.
     * 
     * @return concatenated first and last name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Adds a role to the user.
     * 
     * @param role the role to add
     */
    public void addRole(Role role) {
        if (roles == null) {
            roles = new HashSet<>();
        }
        roles.add(role);
    }

    /**
     * Removes a role from the user.
     * 
     * @param role the role to remove
     */
    public void removeRole(Role role) {
        if (roles != null) {
            roles.remove(role);
        }
    }

    /**
     * Checks if the user has a specific role.
     * 
     * @param roleName the role name to check
     * @return true if the user has the role
     */
    public boolean hasRole(String roleName) {
        if (roles == null) {
            return false;
        }
        return roles.stream().anyMatch(r -> r.getName().equals(roleName));
    }

    /**
     * Checks if the user account is currently active.
     * 
     * @return true if the account is active
     */
    public boolean isAccountActive() {
        return status == UserStatus.ACTIVE && getIsActive();
    }

    /**
     * Checks if the account is currently locked.
     * 
     * @return true if the account is locked
     */
    public boolean isAccountLocked() {
        if (status == UserStatus.LOCKED) {
            return true;
        }
        if (accountLockedUntil != null && accountLockedUntil.isAfter(LocalDateTime.now())) {
            return true;
        }
        return false;
    }

    /**
     * Checks if the membership is still valid.
     * 
     * @return true if membership has not expired
     */
    public boolean isMembershipValid() {
        if (membershipExpiryDate == null) {
            return true;
        }
        return membershipExpiryDate.isAfter(LocalDate.now()) || membershipExpiryDate.isEqual(LocalDate.now());
    }

    /**
     * Records a successful login.
     * 
     * @param ipAddress the IP address of the login
     */
    public void recordSuccessfulLogin(String ipAddress) {
        this.lastLoginAt = LocalDateTime.now();
        this.lastLoginIp = ipAddress;
        this.failedLoginAttempts = 0;
        this.accountLockedUntil = null;
    }

    /**
     * Records a failed login attempt.
     * Returns true if the account should be locked.
     * 
     * @param maxAttempts the maximum allowed attempts
     * @param lockDurationMinutes the lock duration in minutes
     * @return true if the account is now locked
     */
    public boolean recordFailedLogin(int maxAttempts, int lockDurationMinutes) {
        this.failedLoginAttempts = (failedLoginAttempts == null ? 0 : failedLoginAttempts) + 1;
        if (this.failedLoginAttempts >= maxAttempts) {
            this.accountLockedUntil = LocalDateTime.now().plusMinutes(lockDurationMinutes);
            this.status = UserStatus.LOCKED;
            return true;
        }
        return false;
    }

    /**
     * Generates a new email verification token.
     * 
     * @param token the verification token
     * @param expiryHours hours until expiry
     */
    public void setEmailVerificationToken(String token, int expiryHours) {
        this.emailVerificationToken = token;
        this.emailVerificationExpiry = LocalDateTime.now().plusHours(expiryHours);
    }

    /**
     * Verifies the email with the provided token.
     * 
     * @param token the verification token
     * @return true if verification was successful
     */
    public boolean verifyEmail(String token) {
        if (this.emailVerificationToken == null || !this.emailVerificationToken.equals(token)) {
            return false;
        }
        if (this.emailVerificationExpiry != null && this.emailVerificationExpiry.isBefore(LocalDateTime.now())) {
            return false;
        }
        this.emailVerified = true;
        this.emailVerificationToken = null;
        this.emailVerificationExpiry = null;
        if (this.status == UserStatus.PENDING) {
            this.status = UserStatus.ACTIVE;
        }
        return true;
    }

    /**
     * Generates a new password reset token.
     * 
     * @param token the reset token
     * @param expiryHours hours until expiry
     */
    public void setPasswordResetToken(String token, int expiryHours) {
        this.passwordResetToken = token;
        this.passwordResetExpiry = LocalDateTime.now().plusHours(expiryHours);
    }

    /**
     * Clears the password reset token after successful reset.
     */
    public void clearPasswordResetToken() {
        this.passwordResetToken = null;
        this.passwordResetExpiry = null;
    }
}
