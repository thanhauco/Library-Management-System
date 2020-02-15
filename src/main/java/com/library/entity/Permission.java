package com.library.entity;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Permission entity representing granular permissions in the library system.
 * 
 * Permissions define specific actions that can be performed.
 * They are grouped into roles for easier management.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Entity
@Table(name = "permissions", indexes = {
        @Index(name = "idx_permission_name", columnList = "name", unique = true),
        @Index(name = "idx_permission_resource", columnList = "resource")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Permission extends BaseEntity {

    @NotBlank(message = "Permission name is required")
    @Size(min = 2, max = 100, message = "Permission name must be between 2 and 100 characters")
    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Size(max = 255, message = "Display name cannot exceed 255 characters")
    @Column(name = "display_name", length = 255)
    private String displayName;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Column(name = "description", length = 500)
    private String description;

    @Size(max = 50, message = "Resource cannot exceed 50 characters")
    @Column(name = "resource", length = 50)
    private String resource;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", length = 20)
    private PermissionAction action;

    @Size(max = 100, message = "Category cannot exceed 100 characters")
    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "is_system")
    @Builder.Default
    private Boolean isSystem = false;

    @ManyToMany(mappedBy = "permissions", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    /**
     * Permission actions that can be performed on resources.
     */
    public enum PermissionAction {
        CREATE("Create"),
        READ("Read"),
        UPDATE("Update"),
        DELETE("Delete"),
        EXPORT("Export"),
        IMPORT("Import"),
        APPROVE("Approve"),
        MANAGE("Manage");

        private final String displayName;

        PermissionAction(String displayName) {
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
     * Returns the number of roles that have this permission.
     * 
     * @return role count
     */
    public int getRoleCount() {
        return roles != null ? roles.size() : 0;
    }

    /**
     * Generates a permission name from resource and action.
     * 
     * @param resource the resource name
     * @param action the action
     * @return formatted permission name (e.g., "BOOK_CREATE")
     */
    public static String generateName(String resource, PermissionAction action) {
        return resource.toUpperCase() + "_" + action.name();
    }

    // ===========================
    // Standard Permission Names
    // ===========================

    // Book Permissions
    public static final String BOOK_CREATE = "BOOK_CREATE";
    public static final String BOOK_READ = "BOOK_READ";
    public static final String BOOK_UPDATE = "BOOK_UPDATE";
    public static final String BOOK_DELETE = "BOOK_DELETE";
    public static final String BOOK_EXPORT = "BOOK_EXPORT";

    // Author Permissions
    public static final String AUTHOR_CREATE = "AUTHOR_CREATE";
    public static final String AUTHOR_READ = "AUTHOR_READ";
    public static final String AUTHOR_UPDATE = "AUTHOR_UPDATE";
    public static final String AUTHOR_DELETE = "AUTHOR_DELETE";

    // Category Permissions
    public static final String CATEGORY_CREATE = "CATEGORY_CREATE";
    public static final String CATEGORY_READ = "CATEGORY_READ";
    public static final String CATEGORY_UPDATE = "CATEGORY_UPDATE";
    public static final String CATEGORY_DELETE = "CATEGORY_DELETE";

    // Publisher Permissions
    public static final String PUBLISHER_CREATE = "PUBLISHER_CREATE";
    public static final String PUBLISHER_READ = "PUBLISHER_READ";
    public static final String PUBLISHER_UPDATE = "PUBLISHER_UPDATE";
    public static final String PUBLISHER_DELETE = "PUBLISHER_DELETE";

    // User Permissions
    public static final String USER_CREATE = "USER_CREATE";
    public static final String USER_READ = "USER_READ";
    public static final String USER_UPDATE = "USER_UPDATE";
    public static final String USER_DELETE = "USER_DELETE";
    public static final String USER_MANAGE = "USER_MANAGE";

    // Role Permissions
    public static final String ROLE_CREATE = "ROLE_CREATE";
    public static final String ROLE_READ = "ROLE_READ";
    public static final String ROLE_UPDATE = "ROLE_UPDATE";
    public static final String ROLE_DELETE = "ROLE_DELETE";
    public static final String ROLE_MANAGE = "ROLE_MANAGE";

    // Borrowing Permissions
    public static final String BORROW_CREATE = "BORROW_CREATE";
    public static final String BORROW_READ = "BORROW_READ";
    public static final String BORROW_APPROVE = "BORROW_APPROVE";
    public static final String BORROW_RETURN = "BORROW_RETURN";

    // Report Permissions
    public static final String REPORT_VIEW = "REPORT_VIEW";
    public static final String REPORT_EXPORT = "REPORT_EXPORT";
    public static final String REPORT_GENERATE = "REPORT_GENERATE";

    // System Permissions
    public static final String SYSTEM_ADMIN = "SYSTEM_ADMIN";
    public static final String SYSTEM_CONFIG = "SYSTEM_CONFIG";
    public static final String SYSTEM_AUDIT = "SYSTEM_AUDIT";
}
