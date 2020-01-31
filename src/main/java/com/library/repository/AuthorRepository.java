package com.library.repository;

import com.library.entity.Author;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Author entity operations.
 * 
 * Provides CRUD operations and custom queries for managing authors
 * in the library system.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    /**
     * Finds an author by email address.
     * 
     * @param email the email to search for
     * @return Optional containing the author if found
     */
    Optional<Author> findByEmail(String email);

    /**
     * Checks if an author with the given email exists.
     * 
     * @param email the email to check
     * @return true if an author with this email exists
     */
    boolean existsByEmail(String email);

    /**
     * Finds authors by first name (case-insensitive).
     * 
     * @param firstName the first name to search for
     * @param pageable pagination information
     * @return Page of matching authors
     */
    Page<Author> findByFirstNameContainingIgnoreCase(String firstName, Pageable pageable);

    /**
     * Finds authors by last name (case-insensitive).
     * 
     * @param lastName the last name to search for
     * @param pageable pagination information
     * @return Page of matching authors
     */
    Page<Author> findByLastNameContainingIgnoreCase(String lastName, Pageable pageable);

    /**
     * Finds authors by pen name.
     * 
     * @param penName the pen name to search for
     * @return list of authors with matching pen name
     */
    List<Author> findByPenNameContainingIgnoreCase(String penName);

    /**
     * Finds authors by nationality.
     * 
     * @param nationality the nationality to search for
     * @param pageable pagination information
     * @return Page of authors with the specified nationality
     */
    Page<Author> findByNationalityIgnoreCase(String nationality, Pageable pageable);

    /**
     * Finds authors by primary genre.
     * 
     * @param genre the genre to search for
     * @param pageable pagination information
     * @return Page of authors who write in the specified genre
     */
    Page<Author> findByPrimaryGenreContainingIgnoreCase(String genre, Pageable pageable);

    /**
     * Searches authors by name (first name, last name, or pen name).
     * 
     * @param keyword the search keyword
     * @param pageable pagination information
     * @return Page of matching authors
     */
    @Query("SELECT a FROM Author a WHERE " +
           "LOWER(a.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.penName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Author> searchByName(@Param("keyword") String keyword, Pageable pageable);

    /**
     * Finds authors who are still alive (no death date).
     * 
     * @param pageable pagination information
     * @return Page of living authors
     */
    @Query("SELECT a FROM Author a WHERE a.deathDate IS NULL AND a.isActive = true")
    Page<Author> findLivingAuthors(Pageable pageable);

    /**
     * Finds authors with the most books.
     * 
     * @param pageable pagination information
     * @return Page of prolific authors
     */
    @Query("SELECT a FROM Author a LEFT JOIN a.bookAuthors ba " +
           "WHERE a.isActive = true " +
           "GROUP BY a.id ORDER BY COUNT(ba) DESC")
    Page<Author> findMostProlificAuthors(Pageable pageable);

    /**
     * Finds authors who have written books in a specific category.
     * 
     * @param categoryId the category ID
     * @param pageable pagination information
     * @return Page of authors with books in the category
     */
    @Query("SELECT DISTINCT a FROM Author a " +
           "JOIN a.bookAuthors ba " +
           "JOIN ba.book b " +
           "WHERE b.category.id = :categoryId AND a.isActive = true")
    Page<Author> findAuthorsByBookCategory(@Param("categoryId") Long categoryId, Pageable pageable);

    /**
     * Counts the total number of books by an author.
     * 
     * @param authorId the author ID
     * @return count of books by the author
     */
    @Query("SELECT COUNT(ba) FROM BookAuthor ba WHERE ba.author.id = :authorId")
    Long countBooksByAuthor(@Param("authorId") Long authorId);

    /**
     * Finds all active authors.
     * 
     * @param pageable pagination information
     * @return Page of active authors
     */
    Page<Author> findByIsActiveTrue(Pageable pageable);

    /**
     * Finds authors by multiple IDs.
     * 
     * @param ids list of author IDs
     * @return list of authors matching the IDs
     */
    List<Author> findByIdIn(List<Long> ids);

    /**
     * Finds author by first and last name.
     * 
     * @param firstName the first name
     * @param lastName the last name
     * @return Optional containing the author if found
     */
    Optional<Author> findByFirstNameAndLastName(String firstName, String lastName);
}
