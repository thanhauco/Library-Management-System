package com.library.service.impl;

import com.library.dto.CategoryDTO;
import com.library.entity.Category;
import com.library.exception.BadRequestException;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.CategoryMapper;
import com.library.repository.CategoryRepository;
import com.library.service.CategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of the CategoryService interface.
 * 
 * Provides business logic for category management operations
 * including hierarchical category handling.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private static final Logger logger = LoggerFactory.getLogger(CategoryServiceImpl.class);

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        logger.info("Creating new category: {}", categoryDTO.getName());
        
        if (categoryRepository.existsByCode(categoryDTO.getCode())) {
            throw new DuplicateResourceException("Category", "code", categoryDTO.getCode());
        }

        Category category = categoryMapper.toEntity(categoryDTO);
        category.setHierarchyLevel(0);
        category.updateHierarchyPath();
        
        Category savedCategory = categoryRepository.save(category);
        logger.info("Category created successfully with ID: {}", savedCategory.getId());
        return categoryMapper.toDTO(savedCategory);
    }

    @Override
    public CategoryDTO createChildCategory(Long parentId, CategoryDTO categoryDTO) {
        logger.info("Creating child category under parent ID: {}", parentId);
        
        Category parent = categoryRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", parentId));

        if (categoryRepository.existsByCode(categoryDTO.getCode())) {
            throw new DuplicateResourceException("Category", "code", categoryDTO.getCode());
        }

        Category category = categoryMapper.toEntity(categoryDTO);
        parent.addChild(category);
        
        Category savedCategory = categoryRepository.save(category);
        logger.info("Child category created successfully with ID: {}", savedCategory.getId());
        return categoryMapper.toDTO(savedCategory);
    }

    @Override
    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        logger.info("Updating category with ID: {}", id);
        
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        // Check code uniqueness if being updated
        if (categoryDTO.getCode() != null && !categoryDTO.getCode().equals(category.getCode())) {
            if (categoryRepository.existsByCode(categoryDTO.getCode())) {
                throw new DuplicateResourceException("Category", "code", categoryDTO.getCode());
            }
        }

        categoryMapper.updateEntityFromDTO(categoryDTO, category);
        category.updateHierarchyPath();
        
        Category updatedCategory = categoryRepository.save(category);
        logger.info("Category updated successfully with ID: {}", id);
        return categoryMapper.toDTO(updatedCategory);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoryDTO> getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .filter(Category::getIsActive)
                .map(categoryMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoryDTO> getCategoryWithChildren(Long id) {
        return categoryRepository.findById(id)
                .filter(Category::getIsActive)
                .map(categoryMapper::toDTOWithChildren);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoryDTO> getCategoryByCode(String code) {
        return categoryRepository.findByCode(code)
                .filter(Category::getIsActive)
                .map(categoryMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryDTO> getAllCategories(Pageable pageable) {
        return categoryRepository.findByIsActiveTrue(pageable)
                .map(categoryMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> getRootCategories() {
        return categoryRepository.findAllRootCategories().stream()
                .map(categoryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryDTO> getRootCategories(Pageable pageable) {
        return categoryRepository.findRootCategories(pageable)
                .map(categoryMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> getChildCategories(Long parentId) {
        return categoryRepository.findChildCategories(parentId).stream()
                .map(categoryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryDTO> getChildCategories(Long parentId, Pageable pageable) {
        return categoryRepository.findByParentId(parentId, pageable)
                .map(categoryMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> getFeaturedCategories() {
        return categoryRepository.findFeaturedCategories().stream()
                .map(categoryMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryDTO> searchCategoriesByName(String name, Pageable pageable) {
        return categoryRepository.findByNameContainingIgnoreCase(name, pageable)
                .map(categoryMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryDTO> getMostPopularCategories(Pageable pageable) {
        return categoryRepository.findMostPopularCategories(pageable)
                .map(categoryMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> getCategoryTree() {
        return categoryRepository.findAllRootCategories().stream()
                .map(categoryMapper::toDTOWithChildren)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteCategory(Long id) {
        logger.info("Soft deleting category with ID: {}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        
        // Also soft delete all children
        deleteChildrenRecursively(category);
        category.softDelete();
        categoryRepository.save(category);
        
        logger.info("Category soft deleted successfully with ID: {}", id);
    }

    private void deleteChildrenRecursively(Category category) {
        if (category.getChildren() != null) {
            for (Category child : category.getChildren()) {
                deleteChildrenRecursively(child);
                child.softDelete();
            }
        }
    }

    @Override
    public CategoryDTO restoreCategory(Long id) {
        logger.info("Restoring category with ID: {}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        category.restore();
        Category restoredCategory = categoryRepository.save(category);
        logger.info("Category restored successfully with ID: {}", id);
        return categoryMapper.toDTO(restoredCategory);
    }

    @Override
    public CategoryDTO moveCategory(Long categoryId, Long newParentId) {
        logger.info("Moving category {} to new parent {}", categoryId, newParentId);
        
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));

        // Validate not moving to self or descendant
        if (newParentId != null) {
            if (categoryId.equals(newParentId)) {
                throw new BadRequestException("Cannot move category to itself");
            }
            
            Category newParent = categoryRepository.findById(newParentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", newParentId));
            
            if (isDescendant(category, newParent)) {
                throw new BadRequestException("Cannot move category to its descendant");
            }

            // Remove from old parent
            if (category.getParent() != null) {
                category.getParent().getChildren().remove(category);
            }
            
            newParent.addChild(category);
        } else {
            // Moving to root
            if (category.getParent() != null) {
                category.getParent().getChildren().remove(category);
            }
            category.setParent(null);
            category.setHierarchyLevel(0);
            category.updateHierarchyPath();
        }

        Category movedCategory = categoryRepository.save(category);
        updateChildrenHierarchy(movedCategory);
        
        return categoryMapper.toDTO(movedCategory);
    }

    private boolean isDescendant(Category category, Category potentialDescendant) {
        if (category.getChildren() == null) return false;
        for (Category child : category.getChildren()) {
            if (child.getId().equals(potentialDescendant.getId())) return true;
            if (isDescendant(child, potentialDescendant)) return true;
        }
        return false;
    }

    private void updateChildrenHierarchy(Category category) {
        if (category.getChildren() != null) {
            for (Category child : category.getChildren()) {
                child.setHierarchyLevel(category.getHierarchyLevel() + 1);
                child.updateHierarchyPath();
                categoryRepository.save(child);
                updateChildrenHierarchy(child);
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean codeExists(String code) {
        return categoryRepository.existsByCode(code);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAllCategories() {
        return categoryRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countBooksInCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
        return categoryRepository.countBooksInCategoryTree(category.getHierarchyPath());
    }
}
