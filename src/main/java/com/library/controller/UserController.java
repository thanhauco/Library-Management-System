package com.library.controller;

import com.library.dto.UserDTO;
import com.library.entity.User;
import com.library.exception.ResourceNotFoundException;
import com.library.service.UserService;
import com.library.util.PageableUtils;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for User management endpoints.
 * 
 * Provides CRUD operations for managing library users.
 * Most operations require LIBRARIAN or ADMIN role.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/users")
@Api(tags = "Users")
@Validated
@PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Create a new user", notes = "Creates a new user (Admin only)")
    @ApiResponses({
            @ApiResponse(code = 201, message = "User created successfully"),
            @ApiResponse(code = 400, message = "Invalid request data"),
            @ApiResponse(code = 409, message = "Username or email already exists")
    })
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody UserDTO userDTO) {
        logger.info("REST request to create user: {}", userDTO.getUsername());
        UserDTO createdUser = userService.createUser(userDTO);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "Update a user", notes = "Updates an existing user")
    @ApiResponses({
            @ApiResponse(code = 200, message = "User updated successfully"),
            @ApiResponse(code = 400, message = "Invalid request data"),
            @ApiResponse(code = 404, message = "User not found")
    })
    public ResponseEntity<UserDTO> updateUser(
            @ApiParam(value = "User ID", required = true) @PathVariable Long id,
            @Valid @RequestBody UserDTO userDTO) {
        logger.info("REST request to update user ID: {}", id);
        UserDTO updatedUser = userService.updateUser(id, userDTO);
        return ResponseEntity.ok(updatedUser);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "Get a user by ID", notes = "Retrieves a single user")
    @ApiResponses({
            @ApiResponse(code = 200, message = "User found"),
            @ApiResponse(code = 404, message = "User not found")
    })
    public ResponseEntity<UserDTO> getUserById(
            @ApiParam(value = "User ID", required = true) @PathVariable Long id) {
        logger.debug("REST request to get user ID: {}", id);
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    @GetMapping("/username/{username}")
    @ApiOperation(value = "Get a user by username")
    public ResponseEntity<UserDTO> getUserByUsername(
            @ApiParam(value = "Username", required = true) @PathVariable String username) {
        return userService.getUserByUsername(username)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }

    @GetMapping("/email/{email}")
    @ApiOperation(value = "Get a user by email")
    public ResponseEntity<UserDTO> getUserByEmail(
            @ApiParam(value = "Email", required = true) @PathVariable String email) {
        return userService.getUserByEmail(email)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    @GetMapping
    @ApiOperation(value = "Get all users", notes = "Retrieves all users with pagination")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "Page number", dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "size", value = "Page size", dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "sort", value = "Sort field,direction", dataType = "string", paramType = "query")
    })
    public ResponseEntity<Page<UserDTO>> getAllUsers(Pageable pageable) {
        logger.debug("REST request to get all users");
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<UserDTO> users = userService.getAllUsers(validatedPageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/search")
    @ApiOperation(value = "Search users", notes = "Search users by name, username, or email")
    public ResponseEntity<Page<UserDTO>> searchUsers(
            @ApiParam(value = "Search keyword", required = true) @RequestParam String q,
            Pageable pageable) {
        logger.debug("REST request to search users: {}", q);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<UserDTO> users = userService.searchUsers(q, validatedPageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/status/{status}")
    @ApiOperation(value = "Get users by status")
    public ResponseEntity<Page<UserDTO>> getUsersByStatus(
            @ApiParam(value = "User status", required = true) @PathVariable User.UserStatus status,
            Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<UserDTO> users = userService.getUsersByStatus(status, validatedPageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/type/{type}")
    @ApiOperation(value = "Get users by type")
    public ResponseEntity<Page<UserDTO>> getUsersByType(
            @ApiParam(value = "User type", required = true) @PathVariable User.UserType type,
            Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<UserDTO> users = userService.getUsersByType(type, validatedPageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/role/{roleName}")
    @ApiOperation(value = "Get users by role")
    public ResponseEntity<Page<UserDTO>> getUsersByRole(
            @ApiParam(value = "Role name", required = true) @PathVariable String roleName,
            Pageable pageable) {
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<UserDTO> users = userService.getUsersByRole(roleName, validatedPageable);
        return ResponseEntity.ok(users);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Delete a user", notes = "Soft deletes a user (Admin only)")
    @ApiResponses({
            @ApiResponse(code = 204, message = "User deleted successfully"),
            @ApiResponse(code = 404, message = "User not found")
    })
    public ResponseEntity<Void> deleteUser(
            @ApiParam(value = "User ID", required = true) @PathVariable Long id) {
        logger.info("REST request to delete user ID: {}", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Restore a deleted user", notes = "Restores a soft-deleted user")
    public ResponseEntity<UserDTO> restoreUser(
            @ApiParam(value = "User ID", required = true) @PathVariable Long id) {
        logger.info("REST request to restore user ID: {}", id);
        UserDTO restoredUser = userService.restoreUser(id);
        return ResponseEntity.ok(restoredUser);
    }

    @PatchMapping("/{id}/status")
    @ApiOperation(value = "Update user status")
    public ResponseEntity<UserDTO> updateUserStatus(
            @ApiParam(value = "User ID", required = true) @PathVariable Long id,
            @ApiParam(value = "New status", required = true) @RequestParam User.UserStatus status) {
        logger.info("REST request to update status of user ID: {} to {}", id, status);
        UserDTO updatedUser = userService.updateUserStatus(id, status);
        return ResponseEntity.ok(updatedUser);
    }

    @PostMapping("/{userId}/roles/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Add role to user", notes = "Assigns a role to a user (Admin only)")
    public ResponseEntity<Map<String, String>> addRoleToUser(
            @ApiParam(value = "User ID", required = true) @PathVariable Long userId,
            @ApiParam(value = "Role name", required = true) @PathVariable String roleName) {
        logger.info("REST request to add role {} to user {}", roleName, userId);
        userService.addRoleToUser(userId, roleName);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Role added successfully");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{userId}/roles/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Remove role from user", notes = "Removes a role from a user (Admin only)")
    public ResponseEntity<Map<String, String>> removeRoleFromUser(
            @ApiParam(value = "User ID", required = true) @PathVariable Long userId,
            @ApiParam(value = "Role name", required = true) @PathVariable String roleName) {
        logger.info("REST request to remove role {} from user {}", roleName, userId);
        userService.removeRoleFromUser(userId, roleName);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Role removed successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/batch")
    @ApiOperation(value = "Get users by IDs")
    public ResponseEntity<List<UserDTO>> getUsersByIds(@RequestBody List<Long> ids) {
        logger.debug("REST request to get users by IDs: {}", ids);
        List<UserDTO> users = userService.getUsersByIds(ids);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/count")
    @ApiOperation(value = "Count all users")
    public ResponseEntity<Long> countUsers() {
        return ResponseEntity.ok(userService.countAllUsers());
    }

    @GetMapping("/count/active")
    @ApiOperation(value = "Count active users")
    public ResponseEntity<Long> countActiveUsers() {
        return ResponseEntity.ok(userService.countActiveUsers());
    }

    @GetMapping("/check-username")
    @ApiOperation(value = "Check username availability")
    public ResponseEntity<Boolean> checkUsernameExists(@RequestParam String username) {
        return ResponseEntity.ok(userService.usernameExists(username));
    }

    @GetMapping("/check-email")
    @ApiOperation(value = "Check email availability")
    public ResponseEntity<Boolean> checkEmailExists(@RequestParam String email) {
        return ResponseEntity.ok(userService.emailExists(email));
    }
}
// Clean: Format code
