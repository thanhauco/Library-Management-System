package com.library.service;

import com.library.dto.PublisherDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Publisher business operations.
 * 
 * Defines the contract for publisher management including CRUD operations
 * and search functionality.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
public interface PublisherService {

    /**
     * Creates a new publisher.
     * 
     * @param publisherDTO the publisher creation request
     * @return the created publisher as DTO
     */
    PublisherDTO createPublisher(PublisherDTO publisherDTO);

    /**
     * Updates an existing publisher.
     * 
     * @param id the publisher ID
     * @param publisherDTO the update request
     * @return the updated publisher as DTO
     */
    PublisherDTO updatePublisher(Long id, PublisherDTO publisherDTO);

    /**
     * Retrieves a publisher by ID.
     * 
     * @param id the publisher ID
     * @return Optional containing the publisher DTO if found
     */
    Optional<PublisherDTO> getPublisherById(Long id);

    /**
     * Retrieves a publisher by code.
     * 
     * @param code the publisher code
     * @return Optional containing the publisher DTO if found
     */
    Optional<PublisherDTO> getPublisherByCode(String code);

    /**
     * Retrieves all publishers with pagination.
     * 
     * @param pageable pagination information
     * @return Page of publisher DTOs
     */
    Page<PublisherDTO> getAllPublishers(Pageable pageable);

    /**
     * Retrieves active publishers.
     * 
     * @param pageable pagination information
     * @return Page of active publisher DTOs
     */
    Page<PublisherDTO> getActivePublishers(Pageable pageable);

    /**
     * Searches publishers by keyword (name, city, or country).
     * 
     * @param keyword the search term
     * @param pageable pagination information
     * @return Page of matching publisher DTOs
     */
    Page<PublisherDTO> searchPublishers(String keyword, Pageable pageable);

    /**
     * Retrieves publishers by country.
     * 
     * @param country the country
     * @param pageable pagination information
     * @return Page of publisher DTOs in the country
     */
    Page<PublisherDTO> getPublishersByCountry(String country, Pageable pageable);

    /**
     * Retrieves publishers by city.
     * 
     * @param city the city
     * @param pageable pagination information
     * @return Page of publisher DTOs in the city
     */
    Page<PublisherDTO> getPublishersByCity(String city, Pageable pageable);

    /**
     * Retrieves publishers by type.
     * 
     * @param type the publisher type
     * @param pageable pagination information
     * @return Page of publisher DTOs of the type
     */
    Page<PublisherDTO> getPublishersByType(String type, Pageable pageable);

    /**
     * Retrieves publishers by specialization.
     * 
     * @param specialization the specialization
     * @param pageable pagination information
     * @return Page of publisher DTOs with the specialization
     */
    Page<PublisherDTO> getPublishersBySpecialization(String specialization, Pageable pageable);

    /**
     * Retrieves most prolific publishers (by book count).
     * 
     * @param pageable pagination information
     * @return Page of prolific publisher DTOs
     */
    Page<PublisherDTO> getMostProlificPublishers(Pageable pageable);

    /**
     * Deletes a publisher (soft delete).
     * 
     * @param id the publisher ID
     */
    void deletePublisher(Long id);

    /**
     * Restores a soft-deleted publisher.
     * 
     * @param id the publisher ID
     * @return the restored publisher DTO
     */
    PublisherDTO restorePublisher(Long id);

    /**
     * Checks if a publisher code already exists.
     * 
     * @param code the code to check
     * @return true if the code exists
     */
    boolean codeExists(String code);

    /**
     * Retrieves all distinct countries with publishers.
     * 
     * @return list of country names
     */
    List<String> getAllCountries();

    /**
     * Retrieves all distinct cities with publishers.
     * 
     * @return list of city names
     */
    List<String> getAllCities();

    /**
     * Retrieves multiple publishers by their IDs.
     * 
     * @param ids list of publisher IDs
     * @return list of publisher DTOs
     */
    List<PublisherDTO> getPublishersByIds(List<Long> ids);

    /**
     * Counts total publishers.
     * 
     * @return total publisher count
     */
    long countAllPublishers();

    /**
     * Counts books from a publisher.
     * 
     * @param publisherId the publisher ID
     * @return book count
     */
    long countBooksByPublisher(Long publisherId);
}
