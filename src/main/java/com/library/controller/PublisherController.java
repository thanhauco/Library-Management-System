package com.library.controller;

import com.library.config.SwaggerConfig;
import com.library.dto.PublisherDTO;
import com.library.exception.ResourceNotFoundException;
import com.library.service.PublisherService;
import com.library.util.PageableUtils;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * REST Controller for Publisher management endpoints.
 * 
 * Provides CRUD operations and search functionality for publishers
 * in the library system.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/publishers")
@Api(tags = SwaggerConfig.TAG_PUBLISHERS)
@Validated
public class PublisherController {

    private static final Logger logger = LoggerFactory.getLogger(PublisherController.class);

    private final PublisherService publisherService;

    public PublisherController(PublisherService publisherService) {
        this.publisherService = publisherService;
    }

    @PostMapping
    @ApiOperation(value = "Create a new publisher", notes = "Creates a new publisher in the library system")
    @ApiResponses({
            @ApiResponse(code = 201, message = "Publisher created successfully"),
            @ApiResponse(code = 400, message = "Invalid request data"),
            @ApiResponse(code = 409, message = "Publisher with this code already exists")
    })
    public ResponseEntity<PublisherDTO> createPublisher(@Valid @RequestBody PublisherDTO publisherDTO) {
        logger.info("REST request to create publisher: {}", publisherDTO.getName());
        PublisherDTO createdPublisher = publisherService.createPublisher(publisherDTO);
        return new ResponseEntity<>(createdPublisher, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "Update a publisher", notes = "Updates an existing publisher by ID")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Publisher updated successfully"),
            @ApiResponse(code = 400, message = "Invalid request data"),
            @ApiResponse(code = 404, message = "Publisher not found"),
            @ApiResponse(code = 409, message = "Code conflict with another publisher")
    })
    public ResponseEntity<PublisherDTO> updatePublisher(
            @ApiParam(value = "Publisher ID", required = true) @PathVariable Long id,
            @Valid @RequestBody PublisherDTO publisherDTO) {
        logger.info("REST request to update publisher ID: {}", id);
        PublisherDTO updatedPublisher = publisherService.updatePublisher(id, publisherDTO);
        return ResponseEntity.ok(updatedPublisher);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "Get a publisher by ID", notes = "Retrieves a single publisher by its ID")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Publisher found"),
            @ApiResponse(code = 404, message = "Publisher not found")
    })
    public ResponseEntity<PublisherDTO> getPublisherById(
            @ApiParam(value = "Publisher ID", required = true) @PathVariable Long id) {
        logger.debug("REST request to get publisher ID: {}", id);
        return publisherService.getPublisherById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher", "id", id));
    }

    @GetMapping("/code/{code}")
    @ApiOperation(value = "Get a publisher by code", notes = "Retrieves a single publisher by its unique code")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Publisher found"),
            @ApiResponse(code = 404, message = "Publisher not found")
    })
    public ResponseEntity<PublisherDTO> getPublisherByCode(
            @ApiParam(value = "Publisher code", required = true) @PathVariable String code) {
        logger.debug("REST request to get publisher by code: {}", code);
        return publisherService.getPublisherByCode(code)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher", "code", code));
    }

    @GetMapping
    @ApiOperation(value = "Get all publishers", notes = "Retrieves all publishers with pagination")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "Page number (0-based)", dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "size", value = "Page size", dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "sort", value = "Sort field,direction (e.g., name,asc)", dataType = "string", paramType = "query")
    })
    public ResponseEntity<Page<PublisherDTO>> getAllPublishers(Pageable pageable) {
        logger.debug("REST request to get all publishers");
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<PublisherDTO> publishers = publisherService.getAllPublishers(validatedPageable);
        return ResponseEntity.ok(publishers);
    }

    @GetMapping("/active")
    @ApiOperation(value = "Get active publishers", notes = "Retrieves all currently active publishers")
    public ResponseEntity<Page<PublisherDTO>> getActivePublishers(Pageable pageable) {
        logger.debug("REST request to get active publishers");
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<PublisherDTO> publishers = publisherService.getActivePublishers(validatedPageable);
        return ResponseEntity.ok(publishers);
    }

    @GetMapping("/search")
    @ApiOperation(value = "Search publishers", notes = "Search publishers by name, city, or country")
    public ResponseEntity<Page<PublisherDTO>> searchPublishers(
            @ApiParam(value = "Search keyword", required = true) @RequestParam String q,
            Pageable pageable) {
        logger.debug("REST request to search publishers with keyword: {}", q);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<PublisherDTO> publishers = publisherService.searchPublishers(q, validatedPageable);
        return ResponseEntity.ok(publishers);
    }

    @GetMapping("/country/{country}")
    @ApiOperation(value = "Get publishers by country", notes = "Retrieves all publishers in a specific country")
    public ResponseEntity<Page<PublisherDTO>> getPublishersByCountry(
            @ApiParam(value = "Country", required = true) @PathVariable String country,
            Pageable pageable) {
        logger.debug("REST request to get publishers by country: {}", country);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<PublisherDTO> publishers = publisherService.getPublishersByCountry(country, validatedPageable);
        return ResponseEntity.ok(publishers);
    }

    @GetMapping("/city/{city}")
    @ApiOperation(value = "Get publishers by city", notes = "Retrieves all publishers in a specific city")
    public ResponseEntity<Page<PublisherDTO>> getPublishersByCity(
            @ApiParam(value = "City", required = true) @PathVariable String city,
            Pageable pageable) {
        logger.debug("REST request to get publishers by city: {}", city);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<PublisherDTO> publishers = publisherService.getPublishersByCity(city, validatedPageable);
        return ResponseEntity.ok(publishers);
    }

    @GetMapping("/type/{type}")
    @ApiOperation(value = "Get publishers by type", notes = "Retrieves all publishers of a specific type")
    public ResponseEntity<Page<PublisherDTO>> getPublishersByType(
            @ApiParam(value = "Publisher type", required = true) @PathVariable String type,
            Pageable pageable) {
        logger.debug("REST request to get publishers by type: {}", type);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<PublisherDTO> publishers = publisherService.getPublishersByType(type, validatedPageable);
        return ResponseEntity.ok(publishers);
    }

    @GetMapping("/specialization/{specialization}")
    @ApiOperation(value = "Get publishers by specialization", notes = "Retrieves publishers with a specific specialization")
    public ResponseEntity<Page<PublisherDTO>> getPublishersBySpecialization(
            @ApiParam(value = "Specialization", required = true) @PathVariable String specialization,
            Pageable pageable) {
        logger.debug("REST request to get publishers by specialization: {}", specialization);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<PublisherDTO> publishers = publisherService.getPublishersBySpecialization(specialization, validatedPageable);
        return ResponseEntity.ok(publishers);
    }

    @GetMapping("/prolific")
    @ApiOperation(value = "Get most prolific publishers", notes = "Retrieves publishers with the most books")
    public ResponseEntity<Page<PublisherDTO>> getMostProlificPublishers(Pageable pageable) {
        logger.debug("REST request to get most prolific publishers");
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<PublisherDTO> publishers = publisherService.getMostProlificPublishers(validatedPageable);
        return ResponseEntity.ok(publishers);
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "Delete a publisher", notes = "Soft deletes a publisher by ID")
    @ApiResponses({
            @ApiResponse(code = 204, message = "Publisher deleted successfully"),
            @ApiResponse(code = 404, message = "Publisher not found")
    })
    public ResponseEntity<Void> deletePublisher(
            @ApiParam(value = "Publisher ID", required = true) @PathVariable Long id) {
        logger.info("REST request to delete publisher ID: {}", id);
        publisherService.deletePublisher(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @ApiOperation(value = "Restore a deleted publisher", notes = "Restores a soft-deleted publisher")
    public ResponseEntity<PublisherDTO> restorePublisher(
            @ApiParam(value = "Publisher ID", required = true) @PathVariable Long id) {
        logger.info("REST request to restore publisher ID: {}", id);
        PublisherDTO restoredPublisher = publisherService.restorePublisher(id);
        return ResponseEntity.ok(restoredPublisher);
    }

    @GetMapping("/countries")
    @ApiOperation(value = "Get all countries", notes = "Retrieves all distinct countries with publishers")
    public ResponseEntity<List<String>> getAllCountries() {
        logger.debug("REST request to get all countries");
        List<String> countries = publisherService.getAllCountries();
        return ResponseEntity.ok(countries);
    }

    @GetMapping("/cities")
    @ApiOperation(value = "Get all cities", notes = "Retrieves all distinct cities with publishers")
    public ResponseEntity<List<String>> getAllCities() {
        logger.debug("REST request to get all cities");
        List<String> cities = publisherService.getAllCities();
        return ResponseEntity.ok(cities);
    }

    @PostMapping("/batch")
    @ApiOperation(value = "Get publishers by IDs", notes = "Retrieves multiple publishers by their IDs")
    public ResponseEntity<List<PublisherDTO>> getPublishersByIds(@RequestBody List<Long> ids) {
        logger.debug("REST request to get publishers by IDs: {}", ids);
        List<PublisherDTO> publishers = publisherService.getPublishersByIds(ids);
        return ResponseEntity.ok(publishers);
    }

    @GetMapping("/check-code")
    @ApiOperation(value = "Check code availability", notes = "Checks if a publisher code is already in use")
    public ResponseEntity<Boolean> checkCodeExists(
            @ApiParam(value = "Code to check", required = true) @RequestParam String code) {
        boolean exists = publisherService.codeExists(code);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/count")
    @ApiOperation(value = "Count publishers", notes = "Returns the total number of publishers")
    public ResponseEntity<Long> countPublishers() {
        return ResponseEntity.ok(publisherService.countAllPublishers());
    }

    @GetMapping("/{id}/book-count")
    @ApiOperation(value = "Count books by publisher", notes = "Returns the number of books from a publisher")
    public ResponseEntity<Long> countBooksByPublisher(
            @ApiParam(value = "Publisher ID", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(publisherService.countBooksByPublisher(id));
    }
}
