package com.library.controller;

import com.library.config.SwaggerConfig;
import com.library.dto.CategoryDTO;
import com.library.exception.ResourceNotFoundException;
import com.library.service.CategoryService;
import com.library.util.PageableUtils;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * REST Controller for Category management endpoints.
 * 
 * Provides CRUD operations and hierarchical category operations
 * for the library system.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/categories")
@Api(tags = SwaggerConfig.TAG_CATEGORIES)
@Validated
public class CategoryController {

    private static final Logger logger = LoggerFactory.getLogger(CategoryController.class);

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @ApiOperation(value = "Create a new category", notes = "Creates a new root-level category")
    @ApiResponses({
            @ApiResponse(code = 201, message = "Category created successfully"),
            @ApiResponse(code = 400, message = "Invalid request data"),
            @ApiResponse(code = 409, message = "Category with this code already exists")
    })
    public ResponseEntity<CategoryDTO> createCategory(@Valid @RequestBody CategoryDTO categoryDTO) {
        logger.info("REST request to create category: {}", categoryDTO.getName());
        CategoryDTO createdCategory = categoryService.createCategory(categoryDTO);
        return new ResponseEntity<>(createdCategory, HttpStatus.CREATED);
    }

    @PostMapping("/{parentId}/children")
    @ApiOperation(value = "Create a child category", notes = "Creates a new category under a parent category")
    @ApiResponses({
            @ApiResponse(code = 201, message = "Child category created successfully"),
            @ApiResponse(code = 400, message = "Invalid request data"),
            @ApiResponse(code = 404, message = "Parent category not found"),
            @ApiResponse(code = 409, message = "Category with this code already exists")
    })
    public ResponseEntity<CategoryDTO> createChildCategory(
            @ApiParam(value = "Parent category ID", required = true) @PathVariable Long parentId,
            @Valid @RequestBody CategoryDTO categoryDTO) {
        logger.info("REST request to create child category: {} under parent ID: {}", categoryDTO.getName(), parentId);
        CategoryDTO createdCategory = categoryService.createChildCategory(parentId, categoryDTO);
        return new ResponseEntity<>(createdCategory, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "Update a category", notes = "Updates an existing category by ID")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Category updated successfully"),
            @ApiResponse(code = 400, message = "Invalid request data"),
            @ApiResponse(code = 404, message = "Category not found"),
            @ApiResponse(code = 409, message = "Code conflict with another category")
    })
    public ResponseEntity<CategoryDTO> updateCategory(
            @ApiParam(value = "Category ID", required = true) @PathVariable Long id,
            @Valid @RequestBody CategoryDTO categoryDTO) {
        logger.info("REST request to update category ID: {}", id);
        CategoryDTO updatedCategory = categoryService.updateCategory(id, categoryDTO);
        return ResponseEntity.ok(updatedCategory);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "Get a category by ID", notes = "Retrieves a single category by its ID")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Category found"),
            @ApiResponse(code = 404, message = "Category not found")
    })
    public ResponseEntity<CategoryDTO> getCategoryById(
            @ApiParam(value = "Category ID", required = true) @PathVariable Long id) {
        logger.debug("REST request to get category ID: {}", id);
        return categoryService.getCategoryById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }

    @GetMapping("/{id}/with-children")
    @ApiOperation(value = "Get a category with children", notes = "Retrieves a category with all its child categories")
    public ResponseEntity<CategoryDTO> getCategoryWithChildren(
            @ApiParam(value = "Category ID", required = true) @PathVariable Long id) {
        logger.debug("REST request to get category with children, ID: {}", id);
        return categoryService.getCategoryWithChildren(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }

    @GetMapping("/code/{code}")
    @ApiOperation(value = "Get a category by code", notes = "Retrieves a single category by its unique code")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Category found"),
            @ApiResponse(code = 404, message = "Category not found")
    })
    public ResponseEntity<CategoryDTO> getCategoryByCode(
            @ApiParam(value = "Category code", required = true) @PathVariable String code) {
        logger.debug("REST request to get category by code: {}", code);
        return categoryService.getCategoryByCode(code)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "code", code));
    }

    @GetMapping
    @ApiOperation(value = "Get all categories", notes = "Retrieves all categories with pagination")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "Page number (0-based)", dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "size", value = "Page size", dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "sort", value = "Sort field,direction (e.g., name,asc)", dataType = "string", paramType = "query")
    })
    public ResponseEntity<Page<CategoryDTO>> getAllCategories(Pageable pageable) {
        logger.debug("REST request to get all categories");
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<CategoryDTO> categories = categoryService.getAllCategories(validatedPageable);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/root")
    @ApiOperation(value = "Get root categories", notes = "Retrieves all root-level categories (no parent)")
    public ResponseEntity<List<CategoryDTO>> getRootCategories() {
        logger.debug("REST request to get root categories");
        List<CategoryDTO> categories = categoryService.getRootCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}/children")
    @ApiOperation(value = "Get child categories", notes = "Retrieves all direct children of a category")
    public ResponseEntity<List<CategoryDTO>> getChildCategories(
            @ApiParam(value = "Parent category ID", required = true) @PathVariable Long id) {
        logger.debug("REST request to get children of category ID: {}", id);
        List<CategoryDTO> children = categoryService.getChildCategories(id);
        return ResponseEntity.ok(children);
    }

    @GetMapping("/featured")
    @ApiOperation(value = "Get featured categories", notes = "Retrieves all featured categories")
    public ResponseEntity<List<CategoryDTO>> getFeaturedCategories() {
        logger.debug("REST request to get featured categories");
        List<CategoryDTO> categories = categoryService.getFeaturedCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/search")
    @ApiOperation(value = "Search categories", notes = "Search categories by name")
    public ResponseEntity<Page<CategoryDTO>> searchCategories(
            @ApiParam(value = "Search keyword", required = true) @RequestParam String q,
            Pageable pageable) {
        logger.debug("REST request to search categories with keyword: {}", q);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<CategoryDTO> categories = categoryService.searchCategoriesByName(q, validatedPageable);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/popular")
    @ApiOperation(value = "Get popular categories", notes = "Retrieves categories with the most books")
    public ResponseEntity<Page<CategoryDTO>> getMostPopularCategories(Pageable pageable) {
        logger.debug("REST request to get most popular categories");
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<CategoryDTO> categories = categoryService.getMostPopularCategories(validatedPageable);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/tree")
    @ApiOperation(value = "Get category tree", notes = "Retrieves the full hierarchical category tree")
    public ResponseEntity<List<CategoryDTO>> getCategoryTree() {
        logger.debug("REST request to get category tree");
        List<CategoryDTO> tree = categoryService.getCategoryTree();
        return ResponseEntity.ok(tree);
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "Delete a category", notes = "Soft deletes a category and all its children")
    @ApiResponses({
            @ApiResponse(code = 204, message = "Category deleted successfully"),
            @ApiResponse(code = 404, message = "Category not found")
    })
    public ResponseEntity<Void> deleteCategory(
            @ApiParam(value = "Category ID", required = true) @PathVariable Long id) {
        logger.info("REST request to delete category ID: {}", id);
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @ApiOperation(value = "Restore a deleted category", notes = "Restores a soft-deleted category")
    public ResponseEntity<CategoryDTO> restoreCategory(
            @ApiParam(value = "Category ID", required = true) @PathVariable Long id) {
        logger.info("REST request to restore category ID: {}", id);
        CategoryDTO restoredCategory = categoryService.restoreCategory(id);
        return ResponseEntity.ok(restoredCategory);
    }

    @PatchMapping("/{id}/move")
    @ApiOperation(value = "Move a category", notes = "Moves a category to a new parent (or to root if parentId is null)")
    public ResponseEntity<CategoryDTO> moveCategory(
            @ApiParam(value = "Category ID", required = true) @PathVariable Long id,
            @ApiParam(value = "New parent ID (null for root)") @RequestParam(required = false) Long parentId) {
        logger.info("REST request to move category ID: {} to parent: {}", id, parentId);
        CategoryDTO movedCategory = categoryService.moveCategory(id, parentId);
        return ResponseEntity.ok(movedCategory);
    }

    @GetMapping("/check-code")
    @ApiOperation(value = "Check code availability", notes = "Checks if a category code is already in use")
    public ResponseEntity<Boolean> checkCodeExists(
            @ApiParam(value = "Code to check", required = true) @RequestParam String code) {
        boolean exists = categoryService.codeExists(code);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/count")
    @ApiOperation(value = "Count categories", notes = "Returns the total number of categories")
    public ResponseEntity<Long> countCategories() {
        return ResponseEntity.ok(categoryService.countAllCategories());
    }

    @GetMapping("/{id}/book-count")
    @ApiOperation(value = "Count books in category", notes = "Returns the number of books in a category (including subcategories)")
    public ResponseEntity<Long> countBooksInCategory(
            @ApiParam(value = "Category ID", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(categoryService.countBooksInCategory(id));
    }
}
