package com.library.service;

import com.library.dto.CategoryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Category business operations.
 * 
 * Defines the contract for category management including CRUD operations
 * and hierarchical category operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface CategoryService {

    /**
     * Creates a new category.
     * 
     * @param categoryDTO the category creation request
     * @return the created category as DTO
     */
    CategoryDTO createCategory(CategoryDTO categoryDTO);

    /**
     * Creates a child category under a parent.
     * 
     * @param parentId the parent category ID
     * @param categoryDTO the category creation request
     * @return the created category as DTO
     */
    CategoryDTO createChildCategory(Long parentId, CategoryDTO categoryDTO);

    /**
     * Updates an existing category.
     * 
     * @param id the category ID
     * @param categoryDTO the update request
     * @return the updated category as DTO
     */
    CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO);

    /**
     * Retrieves a category by ID.
     * 
     * @param id the category ID
     * @return Optional containing the category DTO if found
     */
    Optional<CategoryDTO> getCategoryById(Long id);

    /**
     * Retrieves a category by ID with all child categories.
     * 
     * @param id the category ID
     * @return Optional containing the category DTO with children if found
     */
    Optional<CategoryDTO> getCategoryWithChildren(Long id);

    /**
     * Retrieves a category by its code.
     * 
     * @param code the category code
     * @return Optional containing the category DTO if found
     */
    Optional<CategoryDTO> getCategoryByCode(String code);

    /**
     * Retrieves all categories with pagination.
     * 
     * @param pageable pagination information
     * @return Page of category DTOs
     */
    Page<CategoryDTO> getAllCategories(Pageable pageable);

    /**
     * Retrieves all root categories (no parent).
     * 
     * @return list of root category DTOs
     */
    List<CategoryDTO> getRootCategories();

    /**
     * Retrieves all root categories with pagination.
     * 
     * @param pageable pagination information
     * @return Page of root category DTOs
     */
    Page<CategoryDTO> getRootCategories(Pageable pageable);

    /**
     * Retrieves child categories of a parent.
     * 
     * @param parentId the parent category ID
     * @return list of child category DTOs
     */
    List<CategoryDTO> getChildCategories(Long parentId);

    /**
     * Retrieves child categories with pagination.
     * 
     * @param parentId the parent category ID
     * @param pageable pagination information
     * @return Page of child category DTOs
     */
    Page<CategoryDTO> getChildCategories(Long parentId, Pageable pageable);

    /**
     * Retrieves featured categories.
     * 
     * @return list of featured category DTOs
     */
    List<CategoryDTO> getFeaturedCategories();

    /**
     * Searches categories by name.
     * 
     * @param name the name to search
     * @param pageable pagination information
     * @return Page of matching category DTOs
     */
    Page<CategoryDTO> searchCategoriesByName(String name, Pageable pageable);

    /**
     * Retrieves the most popular categories (by book count).
     * 
     * @param pageable pagination information
     * @return Page of popular category DTOs
     */
    Page<CategoryDTO> getMostPopularCategories(Pageable pageable);

    /**
     * Retrieves the full category tree starting from roots.
     * 
     * @return list of root categories with children populated
     */
    List<CategoryDTO> getCategoryTree();

    /**
     * Deletes a category (soft delete).
     * 
     * @param id the category ID
     */
    void deleteCategory(Long id);

    /**
     * Restores a soft-deleted category.
     * 
     * @param id the category ID
     * @return the restored category DTO
     */
    CategoryDTO restoreCategory(Long id);

    /**
     * Moves a category to a new parent.
     * 
     * @param categoryId the category ID to move
     * @param newParentId the new parent ID (null for root)
     * @return the updated category DTO
     */
    CategoryDTO moveCategory(Long categoryId, Long newParentId);

    /**
     * Checks if a category code already exists.
     * 
     * @param code the code to check
     * @return true if the code exists
     */
    boolean codeExists(String code);

    /**
     * Counts total categories.
     * 
     * @return total category count
     */
    long countAllCategories();

    /**
     * Counts books in a category (including subcategories).
     * 
     * @param categoryId the category ID
     * @return total book count
     */
    long countBooksInCategory(Long categoryId);
}
