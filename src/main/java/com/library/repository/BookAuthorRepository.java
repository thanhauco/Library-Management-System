package com.library.repository;

import com.library.entity.Book;
import com.library.entity.BookAuthor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for BookAuthor join entity operations.
 * 
 * Manages the many-to-many relationship between books and authors,
 * including author roles and ordering.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Repository
public interface BookAuthorRepository extends JpaRepository<BookAuthor, BookAuthor.BookAuthorId> {

    /**
     * Finds all book-author relationships for a specific book.
     * 
     * @param bookId the book ID
     * @return list of BookAuthor entries for the book
     */
    @Query("SELECT ba FROM BookAuthor ba WHERE ba.book.id = :bookId ORDER BY ba.authorOrder")
    List<BookAuthor> findByBookId(@Param("bookId") Long bookId);

    /**
     * Finds all book-author relationships for a specific author.
     * 
     * @param authorId the author ID
     * @return list of BookAuthor entries for the author
     */
    @Query("SELECT ba FROM BookAuthor ba WHERE ba.author.id = :authorId")
    List<BookAuthor> findByAuthorId(@Param("authorId") Long authorId);

    /**
     * Finds a specific book-author relationship.
     * 
     * @param bookId the book ID
     * @param authorId the author ID
     * @return Optional containing the BookAuthor if found
     */
    @Query("SELECT ba FROM BookAuthor ba WHERE ba.book.id = :bookId AND ba.author.id = :authorId")
    Optional<BookAuthor> findByBookIdAndAuthorId(@Param("bookId") Long bookId, @Param("authorId") Long authorId);

    /**
     * Checks if a book-author relationship exists.
     * 
     * @param bookId the book ID
     * @param authorId the author ID
     * @return true if the relationship exists
     */
    @Query("SELECT COUNT(ba) > 0 FROM BookAuthor ba WHERE ba.book.id = :bookId AND ba.author.id = :authorId")
    boolean existsByBookIdAndAuthorId(@Param("bookId") Long bookId, @Param("authorId") Long authorId);

    /**
     * Finds all book-author relationships with a specific role.
     * 
     * @param role the author role
     * @return list of BookAuthor entries with the specified role
     */
    List<BookAuthor> findByRole(Book.AuthorRole role);

    /**
     * Finds the primary author of a book.
     * 
     * @param bookId the book ID
     * @return Optional containing the primary author's BookAuthor entry
     */
    @Query("SELECT ba FROM BookAuthor ba WHERE ba.book.id = :bookId AND ba.role = 'PRIMARY_AUTHOR' ORDER BY ba.authorOrder")
    Optional<BookAuthor> findPrimaryAuthorByBookId(@Param("bookId") Long bookId);

    /**
     * Finds all co-authors of a book.
     * 
     * @param bookId the book ID
     * @return list of co-author BookAuthor entries
     */
    @Query("SELECT ba FROM BookAuthor ba WHERE ba.book.id = :bookId AND ba.role = 'CO_AUTHOR' ORDER BY ba.authorOrder")
    List<BookAuthor> findCoAuthorsByBookId(@Param("bookId") Long bookId);

    /**
     * Counts the number of authors for a book.
     * 
     * @param bookId the book ID
     * @return count of authors
     */
    @Query("SELECT COUNT(ba) FROM BookAuthor ba WHERE ba.book.id = :bookId")
    Long countAuthorsByBookId(@Param("bookId") Long bookId);

    /**
     * Counts the number of books by an author with a specific role.
     * 
     * @param authorId the author ID
     * @param role the author role
     * @return count of books
     */
    @Query("SELECT COUNT(ba) FROM BookAuthor ba WHERE ba.author.id = :authorId AND ba.role = :role")
    Long countBooksByAuthorIdAndRole(@Param("authorId") Long authorId, @Param("role") Book.AuthorRole role);

    /**
     * Deletes all book-author relationships for a book.
     * 
     * @param bookId the book ID
     */
    @Modifying
    @Query("DELETE FROM BookAuthor ba WHERE ba.book.id = :bookId")
    void deleteByBookId(@Param("bookId") Long bookId);

    /**
     * Deletes all book-author relationships for an author.
     * 
     * @param authorId the author ID
     */
    @Modifying
    @Query("DELETE FROM BookAuthor ba WHERE ba.author.id = :authorId")
    void deleteByAuthorId(@Param("authorId") Long authorId);

    /**
     * Updates the role of an author for a book.
     * 
     * @param bookId the book ID
     * @param authorId the author ID
     * @param role the new role
     * @return number of updated rows
     */
    @Modifying
    @Query("UPDATE BookAuthor ba SET ba.role = :role WHERE ba.book.id = :bookId AND ba.author.id = :authorId")
    int updateRole(@Param("bookId") Long bookId, @Param("authorId") Long authorId, @Param("role") Book.AuthorRole role);

    /**
     * Updates the order of an author for a book.
     * 
     * @param bookId the book ID
     * @param authorId the author ID
     * @param order the new order
     * @return number of updated rows
     */
    @Modifying
    @Query("UPDATE BookAuthor ba SET ba.authorOrder = :order WHERE ba.book.id = :bookId AND ba.author.id = :authorId")
    int updateOrder(@Param("bookId") Long bookId, @Param("authorId") Long authorId, @Param("order") Integer order);

    /**
     * Finds all book-author relationships with authors ordered by their order field.
     * 
     * @param bookId the book ID
     * @return list of BookAuthor entries ordered by authorOrder
     */
    @Query("SELECT ba FROM BookAuthor ba JOIN FETCH ba.author WHERE ba.book.id = :bookId ORDER BY ba.authorOrder")
    List<BookAuthor> findByBookIdWithAuthor(@Param("bookId") Long bookId);
}
