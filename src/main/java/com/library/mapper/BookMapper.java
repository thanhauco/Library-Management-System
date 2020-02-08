package com.library.mapper;

import com.library.dto.BookDTO;
import com.library.dto.BookCreateDTO;
import com.library.dto.BookUpdateDTO;
import com.library.entity.Book;
import com.library.entity.BookAuthor;
import org.mapstruct.*;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * MapStruct mapper for Book entity and DTOs.
 * 
 * Handles conversion between Book entities and various DTOs
 * for API requests and responses.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Mapper(componentModel = "spring", 
        uses = {AuthorMapper.class, CategoryMapper.class, PublisherMapper.class},
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface BookMapper {

    /**
     * Converts a Book entity to BookDTO.
     * 
     * @param book the Book entity
     * @return BookDTO with all book information
     */
    @Mapping(target = "authors", source = "bookAuthors", qualifiedByName = "bookAuthorsToAuthorDTOs")
    @Mapping(target = "isAvailable", expression = "java(book.isAvailable())")
    BookDTO toDTO(Book book);

    /**
     * Converts a list of Book entities to a list of BookDTOs.
     * 
     * @param books list of Book entities
     * @return list of BookDTOs
     */
    List<BookDTO> toDTOList(List<Book> books);

    /**
     * Converts a BookCreateDTO to a Book entity.
     * 
     * @param dto the creation DTO
     * @return Book entity (without relationships set)
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "publisher", ignore = true)
    @Mapping(target = "bookAuthors", ignore = true)
    @Mapping(target = "status", constant = "AVAILABLE")
    @Mapping(target = "availableCopies", source = "totalCopies")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    Book toEntity(BookCreateDTO dto);

    /**
     * Updates an existing Book entity from a BookUpdateDTO.
     * Only non-null fields in the DTO are applied.
     * 
     * @param dto the update DTO
     * @param book the Book entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "publisher", ignore = true)
    @Mapping(target = "bookAuthors", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(BookUpdateDTO dto, @MappingTarget Book book);

    /**
     * Converts BookAuthor set to a sorted list of AuthorDTOs.
     * Authors are sorted by their order in the book.
     * 
     * @param bookAuthors set of BookAuthor relationships
     * @return sorted list of AuthorDTOs
     */
    @Named("bookAuthorsToAuthorDTOs")
    default List<com.library.dto.AuthorDTO> bookAuthorsToAuthorDTOs(Set<BookAuthor> bookAuthors) {
        if (bookAuthors == null || bookAuthors.isEmpty()) {
            return List.of();
        }
        return bookAuthors.stream()
                .sorted(Comparator.comparingInt(BookAuthor::getAuthorOrder))
                .map(ba -> {
                    com.library.dto.AuthorDTO dto = new com.library.dto.AuthorDTO();
                    dto.setId(ba.getAuthor().getId());
                    dto.setFirstName(ba.getAuthor().getFirstName());
                    dto.setLastName(ba.getAuthor().getLastName());
                    dto.setPenName(ba.getAuthor().getPenName());
                    dto.setImageUrl(ba.getAuthor().getImageUrl());
                    dto.setPrimaryGenre(ba.getAuthor().getPrimaryGenre());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * Creates a summary DTO with minimal information for list views.
     * 
     * @param book the Book entity
     * @return BookDTO with essential fields only
     */
    @Named("toSummaryDTO")
    @Mapping(target = "description", ignore = true)
    @Mapping(target = "pageCount", ignore = true)
    @Mapping(target = "edition", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "authors", source = "bookAuthors", qualifiedByName = "bookAuthorsToAuthorDTOs")
    @Mapping(target = "isAvailable", expression = "java(book.isAvailable())")
    BookDTO toSummaryDTO(Book book);
}
