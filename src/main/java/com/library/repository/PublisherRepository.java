package com.library.repository;

import com.library.entity.Publisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Publisher entity operations.
 * 
 * Provides CRUD operations and custom queries for managing publishers
 * in the library system.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Repository
public interface PublisherRepository extends JpaRepository<Publisher, Long> {

    /**
     * Finds a publisher by its unique code.
     * 
     * @param code the publisher code
     * @return Optional containing the publisher if found
     */
    Optional<Publisher> findByCode(String code);

    /**
     * Checks if a publisher with the given code exists.
     * 
     * @param code the code to check
     * @return true if a publisher with this code exists
     */
    boolean existsByCode(String code);

    /**
     * Finds a publisher by name (exact match, case-insensitive).
     * 
     * @param name the publisher name
     * @return Optional containing the publisher if found
     */
    Optional<Publisher> findByNameIgnoreCase(String name);

    /**
     * Finds publishers by name containing the given string.
     * 
     * @param name the name substring to search for
     * @param pageable pagination information
     * @return Page of matching publishers
     */
    Page<Publisher> findByNameContainingIgnoreCase(String name, Pageable pageable);

    /**
     * Finds publishers by country.
     * 
     * @param country the country to search for
     * @param pageable pagination information
     * @return Page of publishers in the specified country
     */
    Page<Publisher> findByCountryIgnoreCase(String country, Pageable pageable);

    /**
     * Finds publishers by city.
     * 
     * @param city the city to search for
     * @param pageable pagination information
     * @return Page of publishers in the specified city
     */
    Page<Publisher> findByCityIgnoreCase(String city, Pageable pageable);

    /**
     * Finds publishers by type.
     * 
     * @param type the publisher type
     * @param pageable pagination information
     * @return Page of publishers of the specified type
     */
    Page<Publisher> findByPublisherType(Publisher.PublisherType type, Pageable pageable);

    /**
     * Finds publishers by status.
     * 
     * @param status the publisher status
     * @param pageable pagination information
     * @return Page of publishers with the specified status
     */
    Page<Publisher> findByStatus(Publisher.PublisherStatus status, Pageable pageable);

    /**
     * Finds all active publishers.
     * 
     * @param pageable pagination information
     * @return Page of active publishers
     */
    @Query("SELECT p FROM Publisher p WHERE p.status = 'ACTIVE' AND p.isActive = true")
    Page<Publisher> findActivePublishers(Pageable pageable);

    /**
     * Searches publishers by name, city, or country.
     * 
     * @param keyword the search keyword
     * @param pageable pagination information
     * @return Page of matching publishers
     */
    @Query("SELECT p FROM Publisher p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.city) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.country) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Publisher> searchPublishers(@Param("keyword") String keyword, Pageable pageable);

    /**
     * Finds publishers by specialization.
     * 
     * @param specialization the specialization to search for
     * @param pageable pagination information
     * @return Page of publishers with matching specialization
     */
    Page<Publisher> findBySpecializationContainingIgnoreCase(String specialization, Pageable pageable);

    /**
     * Finds publishers with the most books.
     * 
     * @param pageable pagination information
     * @return Page of prolific publishers
     */
    @Query("SELECT p FROM Publisher p LEFT JOIN p.books b " +
           "WHERE p.isActive = true AND p.status = 'ACTIVE' " +
           "GROUP BY p.id ORDER BY COUNT(b) DESC")
    Page<Publisher> findMostProlificPublishers(Pageable pageable);

    /**
     * Counts the total number of books from a publisher.
     * 
     * @param publisherId the publisher ID
     * @return count of books from the publisher
     */
    @Query("SELECT COUNT(b) FROM Book b WHERE b.publisher.id = :publisherId AND b.isActive = true")
    Long countBooksByPublisher(@Param("publisherId") Long publisherId);

    /**
     * Finds all distinct countries with publishers.
     * 
     * @return list of countries
     */
    @Query("SELECT DISTINCT p.country FROM Publisher p WHERE p.country IS NOT NULL AND p.isActive = true ORDER BY p.country")
    List<String> findAllCountries();

    /**
     * Finds all distinct cities with publishers.
     * 
     * @return list of cities
     */
    @Query("SELECT DISTINCT p.city FROM Publisher p WHERE p.city IS NOT NULL AND p.isActive = true ORDER BY p.city")
    List<String> findAllCities();

    /**
     * Finds publishers by email domain.
     * 
     * @param domain the email domain (e.g., "penguin.com")
     * @return list of publishers with matching email domain
     */
    @Query("SELECT p FROM Publisher p WHERE p.email LIKE CONCAT('%@', :domain) AND p.isActive = true")
    List<Publisher> findByEmailDomain(@Param("domain") String domain);

    /**
     * Finds all active publishers.
     * 
     * @param pageable pagination information
     * @return Page of active publishers (by isActive flag)
     */
    Page<Publisher> findByIsActiveTrue(Pageable pageable);

    /**
     * Finds publishers by multiple IDs.
     * 
     * @param ids list of publisher IDs
     * @return list of publishers matching the IDs
     */
    List<Publisher> findByIdIn(List<Long> ids);
}
