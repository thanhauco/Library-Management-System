package com.library.entity;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a book category in the library system.
 * 
 * Categories are hierarchical, allowing for parent-child relationships
 * to create a tree structure of topics (e.g., Fiction -> Mystery -> Crime).
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Entity
@Table(name = "categories", indexes = {
        @Index(name = "idx_category_name", columnList = "name"),
        @Index(name = "idx_category_code", columnList = "code", unique = true),
        @Index(name = "idx_category_parent", columnList = "parent_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * The name of the category.
     */
    @NotBlank(message = "Category name is required")
    @Size(min = 2, max = 100, message = "Category name must be between 2 and 100 characters")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * Unique code for the category (e.g., FIC-MYS for Fiction/Mystery).
     */
    @NotBlank(message = "Category code is required")
    @Size(min = 2, max = 20, message = "Category code must be between 2 and 20 characters")
    @Pattern(regexp = "^[A-Z0-9-]+$", message = "Category code must contain only uppercase letters, numbers, and hyphens")
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    /**
     * Description of what types of books belong in this category.
     */
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    @Column(name = "description", length = 1000)
    private String description;

    /**
     * URL or path to the category's icon image.
     */
    @Size(max = 500, message = "Icon URL cannot exceed 500 characters")
    @Column(name = "icon_url", length = 500)
    private String iconUrl;

    /**
     * Color code for UI display (e.g., #FF5733).
     */
    @Size(max = 20, message = "Color code cannot exceed 20 characters")
    @Pattern(regexp = "^#[A-Fa-f0-9]{6}$|^$", message = "Color must be a valid hex code (e.g., #FF5733)")
    @Column(name = "color_code", length = 20)
    private String colorCode;

    /**
     * Display order for sorting categories in UI.
     */
    @Min(value = 0, message = "Display order cannot be negative")
    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    /**
     * Whether this category should be featured/highlighted.
     */
    @Column(name = "is_featured", nullable = false)
    @Builder.Default
    private Boolean isFeatured = false;

    /**
     * The depth level in the category hierarchy (0 for root categories).
     */
    @Column(name = "hierarchy_level", nullable = false)
    @Builder.Default
    private Integer hierarchyLevel = 0;

    /**
     * Full path from root to this category (e.g., "/Fiction/Mystery/Crime").
     */
    @Size(max = 500, message = "Hierarchy path cannot exceed 500 characters")
    @Column(name = "hierarchy_path", length = 500)
    private String hierarchyPath;

    /**
     * Parent category for hierarchical organization.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;

    /**
     * Child categories under this category.
     */
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Category> children = new ArrayList<>();

    /**
     * Books belonging to this category.
     */
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Book> books = new ArrayList<>();

    /**
     * Checks if this is a root-level category (no parent).
     * 
     * @return true if this category has no parent
     */
    public boolean isRootCategory() {
        return parent == null;
    }

    /**
     * Checks if this category has any child categories.
     * 
     * @return true if this category has children
     */
    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }

    /**
     * Returns the number of books in this category.
     * 
     * @return count of books
     */
    public int getBookCount() {
        return books != null ? books.size() : 0;
    }

    /**
     * Returns the total number of books including all descendant categories.
     * 
     * @return total book count in this subtree
     */
    public int getTotalBookCount() {
        int count = getBookCount();
        if (children != null) {
            for (Category child : children) {
                count += child.getTotalBookCount();
            }
        }
        return count;
    }

    /**
     * Adds a child category to this parent category.
     * Automatically updates the child's hierarchy information.
     * 
     * @param child the child category to add
     */
    public void addChild(Category child) {
        children.add(child);
        child.setParent(this);
        child.setHierarchyLevel(this.hierarchyLevel + 1);
        child.updateHierarchyPath();
    }

    /**
     * Removes a child category from this parent.
     * 
     * @param child the child category to remove
     */
    public void removeChild(Category child) {
        children.remove(child);
        child.setParent(null);
        child.setHierarchyLevel(0);
        child.setHierarchyPath("/" + child.getName());
    }

    /**
     * Updates the hierarchy path based on the current parent chain.
     */
    public void updateHierarchyPath() {
        if (parent == null) {
            this.hierarchyPath = "/" + this.name;
        } else {
            this.hierarchyPath = parent.getHierarchyPath() + "/" + this.name;
        }
    }

    /**
     * Pre-persist callback to set hierarchy path.
     */
    @PrePersist
    @PreUpdate
    private void prePersist() {
        if (this.hierarchyPath == null || this.hierarchyPath.isEmpty()) {
            updateHierarchyPath();
        }
    }

    @Override
    public String toString() {
        return String.format("Category[id=%d, name='%s', code='%s']", getId(), name, code);
    }
}
