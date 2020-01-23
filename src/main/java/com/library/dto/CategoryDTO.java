package com.library.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object for Category entity.
 * 
 * Used for transferring category data between layers and in API responses.
 * Supports hierarchical category structure.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Category information")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryDTO {

    @ApiModelProperty(value = "Unique identifier", example = "1")
    private Long id;

    @ApiModelProperty(value = "Category name", example = "Fiction", required = true)
    @NotBlank(message = "Category name is required")
    @Size(min = 2, max = 100, message = "Category name must be between 2 and 100 characters")
    private String name;

    @ApiModelProperty(value = "Unique category code", example = "FIC", required = true)
    @NotBlank(message = "Category code is required")
    @Size(min = 2, max = 20, message = "Category code must be between 2 and 20 characters")
    @Pattern(regexp = "^[A-Z0-9-]+$", message = "Category code must contain only uppercase letters, numbers, and hyphens")
    private String code;

    @ApiModelProperty(value = "Category description")
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    @ApiModelProperty(value = "Icon URL for UI display")
    @Size(max = 500, message = "Icon URL cannot exceed 500 characters")
    private String iconUrl;

    @ApiModelProperty(value = "Color code for UI (hex format)", example = "#FF5733")
    @Size(max = 20, message = "Color code cannot exceed 20 characters")
    @Pattern(regexp = "^#[A-Fa-f0-9]{6}$|^$", message = "Color must be a valid hex code (e.g., #FF5733)")
    private String colorCode;

    @ApiModelProperty(value = "Display order for sorting", example = "1")
    @Min(value = 0, message = "Display order cannot be negative")
    private Integer displayOrder;

    @ApiModelProperty(value = "Whether category is featured", example = "true")
    private Boolean isFeatured;

    @ApiModelProperty(value = "Hierarchy level (0 = root)", example = "0")
    private Integer hierarchyLevel;

    @ApiModelProperty(value = "Full hierarchy path", example = "/Fiction/Mystery")
    private String hierarchyPath;

    @ApiModelProperty(value = "Parent category ID")
    private Long parentId;

    @ApiModelProperty(value = "Parent category name")
    private String parentName;

    @ApiModelProperty(value = "Number of books in this category")
    private Integer bookCount;

    @ApiModelProperty(value = "Total books including subcategories")
    private Integer totalBookCount;

    @ApiModelProperty(value = "Number of child categories")
    private Integer childCount;

    @ApiModelProperty(value = "Child categories")
    @Builder.Default
    private List<CategoryDTO> children = new ArrayList<>();

    @ApiModelProperty(value = "Record creation timestamp")
    private LocalDateTime createdAt;

    @ApiModelProperty(value = "Last update timestamp")
    private LocalDateTime updatedAt;

    /**
     * Checks if this is a root-level category.
     * 
     * @return true if no parent
     */
    public boolean isRootCategory() {
        return parentId == null;
    }

    /**
     * Checks if this category has children.
     * 
     * @return true if has child categories
     */
    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }

    /**
     * Returns the breadcrumb path as a list of category names.
     * 
     * @return list of category names from root to this category
     */
    public List<String> getBreadcrumb() {
        List<String> breadcrumb = new ArrayList<>();
        if (hierarchyPath != null && !hierarchyPath.isEmpty()) {
            String[] parts = hierarchyPath.split("/");
            for (String part : parts) {
                if (!part.isEmpty()) {
                    breadcrumb.add(part);
                }
            }
        }
        return breadcrumb;
    }

    /**
     * Returns formatted display string with level indicators.
     * 
     * @return indented category name based on level
     */
    public String getIndentedName() {
        if (hierarchyLevel == null || hierarchyLevel == 0) {
            return name;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hierarchyLevel; i++) {
            sb.append("  ");
        }
        sb.append("└ ").append(name);
        return sb.toString();
    }
}
