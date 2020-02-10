package com.library.entity;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Role entity representing user roles in the library system.
 * 
 * Roles define the access level and permissions granted to users.
 * Common roles include MEMBER, LIBRARIAN, and ADMIN.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Entity
@Table(name = "roles", indexes = {
        @Index(name = "idx_role_name", columnList = "name", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role extends BaseEntity {

    @NotBlank(message = "Role name is required")
    @Size(min = 2, max = 50, message = "Role name must be between 2 and 50 characters")
    @Pattern(regexp = "^ROLE_[A-Z_]+$", message = "Role name must start with 'ROLE_' and contain only uppercase letters and underscores")
    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;

    @Size(max = 255, message = "Display name cannot exceed 255 characters")
    @Column(name = "display_name", length = 255)
    private String displayName;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "is_default")
    @Builder.Default
    private Boolean isDefault = false;

    @Column(name = "hierarchy_level")
    @Builder.Default
    private Integer hierarchyLevel = 0;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "role_permissions",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    @Builder.Default
    private Set<Permission> permissions = new HashSet<>();

    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<User> users = new HashSet<>();

    // ===========================
    // Business Logic Methods
    // ===========================

    /**
     * Adds a permission to this role.
     * 
     * @param permission the permission to add
     */
    public void addPermission(Permission permission) {
        if (permissions == null) {
            permissions = new HashSet<>();
        }
        permissions.add(permission);
    }

    /**
     * Removes a permission from this role.
     * 
     * @param permission the permission to remove
     */
    public void removePermission(Permission permission) {
        if (permissions != null) {
            permissions.remove(permission);
        }
    }

    /**
     * Checks if this role has a specific permission.
     * 
     * @param permissionName the permission name to check
     * @return true if the role has the permission
     */
    public boolean hasPermission(String permissionName) {
        if (permissions == null) {
            return false;
        }
        return permissions.stream().anyMatch(p -> p.getName().equals(permissionName));
    }

    /**
     * Returns the number of users with this role.
     * 
     * @return user count
     */
    public int getUserCount() {
        return users != null ? users.size() : 0;
    }

    /**
     * Returns the number of permissions in this role.
     * 
     * @return permission count
     */
    public int getPermissionCount() {
        return permissions != null ? permissions.size() : 0;
    }

    /**
     * Gets the role name without the ROLE_ prefix for display.
     * 
     * @return simple role name
     */
    public String getSimpleName() {
        if (name != null && name.startsWith("ROLE_")) {
            return name.substring(5);
        }
        return name;
    }

    // ===========================
    // Standard Role Names
    // ===========================

    /** Role for library members (borrowers) */
    public static final String ROLE_MEMBER = "ROLE_MEMBER";
    
    /** Role for library staff who manage day-to-day operations */
    public static final String ROLE_LIBRARIAN = "ROLE_LIBRARIAN";
    
    /** Role for system administrators with full access */
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    
    /** Role for guest users with limited access */
    public static final String ROLE_GUEST = "ROLE_GUEST";
    
    /** Role for senior librarians with additional privileges */
    public static final String ROLE_SENIOR_LIBRARIAN = "ROLE_SENIOR_LIBRARIAN";
}
