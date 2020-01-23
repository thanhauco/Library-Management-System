package com.library.mapper;

import com.library.dto.CategoryDTO;
import com.library.entity.Category;
import org.mapstruct.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * MapStruct mapper for Category entity and DTOs.
 * 
 * Handles conversion between Category entities and CategoryDTOs
 * for API requests and responses, including hierarchical mapping.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CategoryMapper {

    /**
     * Converts a Category entity to CategoryDTO.
     * 
     * @param category the Category entity
     * @return CategoryDTO with all category information
     */
    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "parentName", source = "parent.name")
    @Mapping(target = "bookCount", expression = "java(category.getBookCount())")
    @Mapping(target = "totalBookCount", expression = "java(category.getTotalBookCount())")
    @Mapping(target = "childCount", expression = "java(category.getChildren() != null ? category.getChildren().size() : 0)")
    @Mapping(target = "children", ignore = true)
    CategoryDTO toDTO(Category category);

    /**
     * Converts a Category entity to CategoryDTO with children.
     * 
     * @param category the Category entity
     * @return CategoryDTO with children populated
     */
    @Named("toDTOWithChildren")
    default CategoryDTO toDTOWithChildren(Category category) {
        CategoryDTO dto = toDTO(category);
        if (category.getChildren() != null && !category.getChildren().isEmpty()) {
            List<CategoryDTO> childDTOs = category.getChildren().stream()
                    .filter(Category::getIsActive)
                    .map(this::toDTOWithChildren)
                    .collect(Collectors.toList());
            dto.setChildren(childDTOs);
        }
        return dto;
    }

    /**
     * Converts a list of Category entities to a list of CategoryDTOs.
     * 
     * @param categories list of Category entities
     * @return list of CategoryDTOs
     */
    List<CategoryDTO> toDTOList(List<Category> categories);

    /**
     * Converts a CategoryDTO to a Category entity.
     * Used for creating new categories.
     * 
     * @param dto the CategoryDTO
     * @return Category entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "books", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    Category toEntity(CategoryDTO dto);

    /**
     * Updates an existing Category entity from a CategoryDTO.
     * Only non-null fields in the DTO are applied.
     * 
     * @param dto the CategoryDTO with updates
     * @param category the Category entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "books", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(CategoryDTO dto, @MappingTarget Category category);

    /**
     * Creates a summary DTO with minimal information for dropdowns.
     * 
     * @param category the Category entity
     * @return CategoryDTO with essential fields only
     */
    @Named("toSummaryDTO")
    @Mapping(target = "description", ignore = true)
    @Mapping(target = "iconUrl", ignore = true)
    @Mapping(target = "colorCode", ignore = true)
    @Mapping(target = "childCount", ignore = true)
    @Mapping(target = "totalBookCount", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "parentName", source = "parent.name")
    @Mapping(target = "bookCount", expression = "java(category.getBookCount())")
    CategoryDTO toSummaryDTO(Category category);

    /**
     * Converts a list of Category entities to a list of summary DTOs.
     * 
     * @param categories list of Category entities
     * @return list of summary CategoryDTOs
     */
    @IterableMapping(qualifiedByName = "toSummaryDTO")
    List<CategoryDTO> toSummaryDTOList(List<Category> categories);
}
