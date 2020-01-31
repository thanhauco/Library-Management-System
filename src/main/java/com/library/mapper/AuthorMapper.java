package com.library.mapper;

import com.library.dto.AuthorDTO;
import com.library.entity.Author;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for Author entity and DTOs.
 * 
 * Handles conversion between Author entities and AuthorDTOs
 * for API requests and responses.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AuthorMapper {

    /**
     * Converts an Author entity to AuthorDTO.
     * 
     * @param author the Author entity
     * @return AuthorDTO with all author information
     */
    @Mapping(target = "bookCount", expression = "java(author.getBookCount())")
    AuthorDTO toDTO(Author author);

    /**
     * Converts a list of Author entities to a list of AuthorDTOs.
     * 
     * @param authors list of Author entities
     * @return list of AuthorDTOs
     */
    List<AuthorDTO> toDTOList(List<Author> authors);

    /**
     * Converts an AuthorDTO to an Author entity.
     * Used for creating new authors.
     * 
     * @param dto the AuthorDTO
     * @return Author entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bookAuthors", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    Author toEntity(AuthorDTO dto);

    /**
     * Updates an existing Author entity from an AuthorDTO.
     * Only non-null fields in the DTO are applied.
     * 
     * @param dto the AuthorDTO with updates
     * @param author the Author entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bookAuthors", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(AuthorDTO dto, @MappingTarget Author author);

    /**
     * Creates a summary DTO with minimal information for list views.
     * 
     * @param author the Author entity
     * @return AuthorDTO with essential fields only
     */
    @Named("toSummaryDTO")
    @Mapping(target = "biography", ignore = true)
    @Mapping(target = "awards", ignore = true)
    @Mapping(target = "websiteUrl", ignore = true)
    @Mapping(target = "twitterHandle", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "bookCount", expression = "java(author.getBookCount())")
    AuthorDTO toSummaryDTO(Author author);

    /**
     * Converts a list of Author entities to a list of summary DTOs.
     * 
     * @param authors list of Author entities
     * @return list of summary AuthorDTOs
     */
    @IterableMapping(qualifiedByName = "toSummaryDTO")
    List<AuthorDTO> toSummaryDTOList(List<Author> authors);

    /**
     * After mapping callback to set derived properties.
     * 
     * @param author the source Author entity
     * @param dto the target AuthorDTO
     */
    @AfterMapping
    default void afterMapping(Author author, @MappingTarget AuthorDTO dto) {
        if (author != null) {
            dto.setBookCount(author.getBookCount());
        }
    }
}
