package com.library.repository;

import com.library.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Category entity operations.
 * 
 * Provides CRUD operations and custom queries for managing categories
 * in the library system, including hierarchical category operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Finds a category by its unique code.
     * 
     * @param code the category code
     * @return Optional containing the category if found
     */
    Optional<Category> findByCode(String code);

    /**
     * Checks if a category with the given code exists.
     * 
     * @param code the code to check
     * @return true if a category with this code exists
     */
    boolean existsByCode(String code);

    /**
     * Finds a category by its name (exact match, case-insensitive).
     * 
     * @param name the category name
     * @return Optional containing the category if found
     */
    Optional<Category> findByNameIgnoreCase(String name);

    /**
     * Finds categories by name containing the given string.
     * 
     * @param name the name substring to search for
     * @param pageable pagination information
     * @return Page of matching categories
     */
    Page<Category> findByNameContainingIgnoreCase(String name, Pageable pageable);

    /**
     * Finds all root-level categories (no parent).
     * 
     * @param pageable pagination information
     * @return Page of root categories
     */
    @Query("SELECT c FROM Category c WHERE c.parent IS NULL AND c.isActive = true ORDER BY c.displayOrder, c.name")
    Page<Category> findRootCategories(Pageable pageable);

    /**
     * Finds all root-level categories as a list.
     * 
     * @return list of root categories
     */
    @Query("SELECT c FROM Category c WHERE c.parent IS NULL AND c.isActive = true ORDER BY c.displayOrder, c.name")
    List<Category> findAllRootCategories();

    /**
     * Finds all child categories of a parent.
     * 
     * @param parentId the parent category ID
     * @return list of child categories
     */
    @Query("SELECT c FROM Category c WHERE c.parent.id = :parentId AND c.isActive = true ORDER BY c.displayOrder, c.name")
    List<Category> findChildCategories(@Param("parentId") Long parentId);

    /**
     * Finds all child categories of a parent with pagination.
     * 
     * @param parentId the parent category ID
     * @param pageable pagination information
     * @return Page of child categories
     */
    Page<Category> findByParentId(Long parentId, Pageable pageable);

    /**
     * Finds all featured categories.
     * 
     * @return list of featured categories
     */
    @Query("SELECT c FROM Category c WHERE c.isFeatured = true AND c.isActive = true ORDER BY c.displayOrder")
    List<Category> findFeaturedCategories();

    /**
     * Finds categories at a specific hierarchy level.
     * 
     * @param level the hierarchy level (0 = root)
     * @param pageable pagination information
     * @return Page of categories at the specified level
     */
    Page<Category> findByHierarchyLevel(Integer level, Pageable pageable);

    /**
     * Finds categories by hierarchy path prefix.
     * 
     * @param pathPrefix the path prefix to match
     * @param pageable pagination information
     * @return Page of categories under the path
     */
    @Query("SELECT c FROM Category c WHERE c.hierarchyPath LIKE :pathPrefix% AND c.isActive = true")
    Page<Category> findByHierarchyPathStartingWith(@Param("pathPrefix") String pathPrefix, Pageable pageable);

    /**
     * Counts the total number of books in a category and its descendants.
     * 
     * @param hierarchyPath the hierarchy path
     * @return total book count
     */
    @Query("SELECT COUNT(b) FROM Book b JOIN b.category c WHERE c.hierarchyPath LIKE :hierarchyPath% AND b.isActive = true")
    Long countBooksInCategoryTree(@Param("hierarchyPath") String hierarchyPath);

    /**
     * Finds categories with the most books.
     * 
     * @param pageable pagination information
     * @return Page of popular categories
     */
    @Query("SELECT c FROM Category c LEFT JOIN c.books b " +
           "WHERE c.isActive = true " +
           "GROUP BY c.id ORDER BY COUNT(b) DESC")
    Page<Category> findMostPopularCategories(Pageable pageable);

    /**
     * Finds all active categories ordered by display order and name.
     * 
     * @return list of all active categories
     */
    @Query("SELECT c FROM Category c WHERE c.isActive = true ORDER BY c.hierarchyLevel, c.displayOrder, c.name")
    List<Category> findAllActiveOrdered();

    /**
     * Counts the number of child categories for a parent.
     * 
     * @param parentId the parent category ID
     * @return count of child categories
     */
    @Query("SELECT COUNT(c) FROM Category c WHERE c.parent.id = :parentId AND c.isActive = true")
    Long countChildCategories(@Param("parentId") Long parentId);

    /**
     * Finds all active categories.
     * 
     * @param pageable pagination information
     * @return Page of active categories
     */
    Page<Category> findByIsActiveTrue(Pageable pageable);
}
