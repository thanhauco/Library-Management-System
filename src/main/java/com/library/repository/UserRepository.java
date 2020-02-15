package com.library.repository;

import com.library.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    // ===========================
    // Basic Finders
    // ===========================

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByMemberId(String memberId);

    Optional<User> findByEmailVerificationToken(String token);

    Optional<User> findByPasswordResetToken(String token);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByMemberId(String memberId);

    // ===========================
    // Status and Type Queries
    // ===========================

    Page<User> findByStatus(User.UserStatus status, Pageable pageable);

    Page<User> findByUserType(User.UserType userType, Pageable pageable);

    Page<User> findByStatusAndUserType(User.UserStatus status, User.UserType userType, Pageable pageable);

    Page<User> findByIsActiveTrue(Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.status = 'ACTIVE' AND u.isActive = true")
    Page<User> findActiveUsers(Pageable pageable);

    // ===========================
    // Search Queries
    // ===========================

    @Query("SELECT u FROM User u WHERE u.isActive = true AND " +
           "(LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<User> searchUsers(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.isActive = true AND " +
           "(LOWER(u.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<User> findByName(@Param("name") String name, Pageable pageable);

    // ===========================
    // Role-based Queries
    // ===========================

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName AND u.isActive = true")
    Page<User> findByRoleName(@Param("roleName") String roleName, Pageable pageable);

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.id = :roleId AND u.isActive = true")
    Page<User> findByRoleId(@Param("roleId") Long roleId, Pageable pageable);

    @Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.name = :roleName AND u.isActive = true")
    long countByRoleName(@Param("roleName") String roleName);

    // ===========================
    // Authentication Queries
    // ===========================

    @Query("SELECT u FROM User u WHERE (u.username = :usernameOrEmail OR u.email = :usernameOrEmail) AND u.isActive = true")
    Optional<User> findByUsernameOrEmail(@Param("usernameOrEmail") String usernameOrEmail);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles r LEFT JOIN FETCH r.permissions WHERE u.username = :username")
    Optional<User> findByUsernameWithRolesAndPermissions(@Param("username") String username);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.id = :id")
    Optional<User> findByIdWithRoles(@Param("id") Long id);

    // ===========================
    // Password and Verification
    // ===========================

    @Query("SELECT u FROM User u WHERE u.emailVerificationToken = :token AND u.emailVerificationExpiry > :now")
    Optional<User> findByValidEmailVerificationToken(@Param("token") String token, @Param("now") LocalDateTime now);

    @Query("SELECT u FROM User u WHERE u.passwordResetToken = :token AND u.passwordResetExpiry > :now")
    Optional<User> findByValidPasswordResetToken(@Param("token") String token, @Param("now") LocalDateTime now);

    // ===========================
    // Account Locking Queries
    // ===========================

    @Query("SELECT u FROM User u WHERE u.status = 'LOCKED' AND u.accountLockedUntil < :now")
    List<User> findLockedAccountsToUnlock(@Param("now") LocalDateTime now);

    @Modifying
    @Query("UPDATE User u SET u.status = 'ACTIVE', u.accountLockedUntil = NULL, u.failedLoginAttempts = 0 " +
           "WHERE u.status = 'LOCKED' AND u.accountLockedUntil < :now")
    int unlockExpiredLockedAccounts(@Param("now") LocalDateTime now);

    // ===========================
    // Membership Queries
    // ===========================

    @Query("SELECT u FROM User u WHERE u.membershipExpiryDate < :date AND u.status = 'ACTIVE'")
    List<User> findExpiredMemberships(@Param("date") java.time.LocalDate date);

    @Query("SELECT u FROM User u WHERE u.membershipExpiryDate BETWEEN :startDate AND :endDate AND u.status = 'ACTIVE'")
    List<User> findExpiringMemberships(@Param("startDate") java.time.LocalDate startDate, 
                                       @Param("endDate") java.time.LocalDate endDate);

    // ===========================
    // Statistics Queries
    // ===========================

    @Query("SELECT COUNT(u) FROM User u WHERE u.status = :status")
    long countByStatus(@Param("status") User.UserStatus status);

    @Query("SELECT COUNT(u) FROM User u WHERE u.userType = :userType AND u.isActive = true")
    long countByUserType(@Param("userType") User.UserType userType);

    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt >= :since")
    long countNewUsersSince(@Param("since") LocalDateTime since);

    @Query("SELECT COUNT(u) FROM User u WHERE u.lastLoginAt >= :since")
    long countActiveUsersSince(@Param("since") LocalDateTime since);

    // ===========================
    // Batch Operations
    // ===========================

    List<User> findByIdIn(List<Long> ids);

    @Modifying
    @Query("UPDATE User u SET u.status = :status WHERE u.id IN :ids")
    int updateStatusForUsers(@Param("ids") List<Long> ids, @Param("status") User.UserStatus status);
}
