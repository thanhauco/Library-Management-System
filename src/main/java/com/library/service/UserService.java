package com.library.service;

import com.library.dto.UserDTO;
import com.library.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for User management operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface UserService {

    UserDTO createUser(UserDTO userDTO);

    UserDTO updateUser(Long id, UserDTO userDTO);

    Optional<UserDTO> getUserById(Long id);

    Optional<UserDTO> getUserByUsername(String username);

    Optional<UserDTO> getUserByEmail(String email);

    Page<UserDTO> getAllUsers(Pageable pageable);

    Page<UserDTO> searchUsers(String keyword, Pageable pageable);

    Page<UserDTO> getUsersByStatus(User.UserStatus status, Pageable pageable);

    Page<UserDTO> getUsersByType(User.UserType type, Pageable pageable);

    Page<UserDTO> getUsersByRole(String roleName, Pageable pageable);

    void deleteUser(Long id);

    UserDTO restoreUser(Long id);

    UserDTO updateUserStatus(Long id, User.UserStatus status);

    void addRoleToUser(Long userId, String roleName);

    void removeRoleFromUser(Long userId, String roleName);

    List<UserDTO> getUsersByIds(List<Long> ids);

    long countAllUsers();

    long countActiveUsers();

    long countUsersByType(User.UserType type);

    boolean usernameExists(String username);

    boolean emailExists(String email);
}
