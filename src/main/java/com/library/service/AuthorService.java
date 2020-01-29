package com.library.service;

import com.library.dto.AuthorDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Author business operations.
 * 
 * Defines the contract for author management including CRUD operations
 * and search functionality.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface AuthorService {

    /**
     * Creates a new author.
     * 
     * @param authorDTO the author creation request
     * @return the created author as DTO
     */
    AuthorDTO createAuthor(AuthorDTO authorDTO);

    /**
     * Updates an existing author.
     * 
     * @param id the author ID
     * @param authorDTO the update request
     * @return the updated author as DTO
     */
    AuthorDTO updateAuthor(Long id, AuthorDTO authorDTO);

    /**
     * Retrieves an author by ID.
     * 
     * @param id the author ID
     * @return Optional containing the author DTO if found
     */
    Optional<AuthorDTO> getAuthorById(Long id);

    /**
     * Retrieves an author by email.
     * 
     * @param email the author email
     * @return Optional containing the author DTO if found
     */
    Optional<AuthorDTO> getAuthorByEmail(String email);

    /**
     * Retrieves all authors with pagination.
     * 
     * @param pageable pagination information
     * @return Page of author DTOs
     */
    Page<AuthorDTO> getAllAuthors(Pageable pageable);

    /**
     * Searches authors by name (first name, last name, or pen name).
     * 
     * @param keyword the search term
     * @param pageable pagination information
     * @return Page of matching author DTOs
     */
    Page<AuthorDTO> searchAuthorsByName(String keyword, Pageable pageable);

    /**
     * Retrieves authors by nationality.
     * 
     * @param nationality the nationality
     * @param pageable pagination information
     * @return Page of author DTOs with the specified nationality
     */
    Page<AuthorDTO> getAuthorsByNationality(String nationality, Pageable pageable);

    /**
     * Retrieves authors by primary genre.
     * 
     * @param genre the genre
     * @param pageable pagination information
     * @return Page of author DTOs who write in the specified genre
     */
    Page<AuthorDTO> getAuthorsByGenre(String genre, Pageable pageable);

    /**
     * Retrieves living authors (no death date).
     * 
     * @param pageable pagination information
     * @return Page of living author DTOs
     */
    Page<AuthorDTO> getLivingAuthors(Pageable pageable);

    /**
     * Retrieves most prolific authors (by book count).
     * 
     * @param pageable pagination information
     * @return Page of prolific author DTOs
     */
    Page<AuthorDTO> getMostProlificAuthors(Pageable pageable);

    /**
     * Retrieves authors who have written books in a specific category.
     * 
     * @param categoryId the category ID
     * @param pageable pagination information
     * @return Page of author DTOs
     */
    Page<AuthorDTO> getAuthorsByBookCategory(Long categoryId, Pageable pageable);

    /**
     * Deletes an author (soft delete).
     * 
     * @param id the author ID
     */
    void deleteAuthor(Long id);

    /**
     * Restores a soft-deleted author.
     * 
     * @param id the author ID
     * @return the restored author DTO
     */
    AuthorDTO restoreAuthor(Long id);

    /**
     * Checks if an email already exists.
     * 
     * @param email the email to check
     * @return true if the email exists
     */
    boolean emailExists(String email);

    /**
     * Retrieves multiple authors by their IDs.
     * 
     * @param ids list of author IDs
     * @return list of author DTOs
     */
    List<AuthorDTO> getAuthorsByIds(List<Long> ids);

    /**
     * Counts total authors.
     * 
     * @return total author count
     */
    long countAllAuthors();

    /**
     * Gets the number of books by an author.
     * 
     * @param authorId the author ID
     * @return book count
     */
    long countBooksByAuthor(Long authorId);
}
