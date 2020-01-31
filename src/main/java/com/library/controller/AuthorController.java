package com.library.controller;

import com.library.config.SwaggerConfig;
import com.library.dto.AuthorDTO;
import com.library.exception.ResourceNotFoundException;
import com.library.service.AuthorService;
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
 * REST Controller for Author management endpoints.
 * 
 * Provides CRUD operations and search functionality for authors
 * in the library system.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@RestController
@RequestMapping("/api/v1/authors")
@Api(tags = SwaggerConfig.TAG_AUTHORS)
@Validated
public class AuthorController {

    private static final Logger logger = LoggerFactory.getLogger(AuthorController.class);

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @PostMapping
    @ApiOperation(value = "Create a new author", notes = "Creates a new author in the library system")
    @ApiResponses({
            @ApiResponse(code = 201, message = "Author created successfully"),
            @ApiResponse(code = 400, message = "Invalid request data"),
            @ApiResponse(code = 409, message = "Author with this email already exists")
    })
    public ResponseEntity<AuthorDTO> createAuthor(@Valid @RequestBody AuthorDTO authorDTO) {
        logger.info("REST request to create author: {} {}", authorDTO.getFirstName(), authorDTO.getLastName());
        AuthorDTO createdAuthor = authorService.createAuthor(authorDTO);
        return new ResponseEntity<>(createdAuthor, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "Update an author", notes = "Updates an existing author by ID")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Author updated successfully"),
            @ApiResponse(code = 400, message = "Invalid request data"),
            @ApiResponse(code = 404, message = "Author not found"),
            @ApiResponse(code = 409, message = "Email conflict with another author")
    })
    public ResponseEntity<AuthorDTO> updateAuthor(
            @ApiParam(value = "Author ID", required = true) @PathVariable Long id,
            @Valid @RequestBody AuthorDTO authorDTO) {
        logger.info("REST request to update author ID: {}", id);
        AuthorDTO updatedAuthor = authorService.updateAuthor(id, authorDTO);
        return ResponseEntity.ok(updatedAuthor);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "Get an author by ID", notes = "Retrieves a single author by their ID")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Author found"),
            @ApiResponse(code = 404, message = "Author not found")
    })
    public ResponseEntity<AuthorDTO> getAuthorById(
            @ApiParam(value = "Author ID", required = true) @PathVariable Long id) {
        logger.debug("REST request to get author ID: {}", id);
        return authorService.getAuthorById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Author", "id", id));
    }

    @GetMapping("/email/{email}")
    @ApiOperation(value = "Get an author by email", notes = "Retrieves a single author by their email")
    @ApiResponses({
            @ApiResponse(code = 200, message = "Author found"),
            @ApiResponse(code = 404, message = "Author not found")
    })
    public ResponseEntity<AuthorDTO> getAuthorByEmail(
            @ApiParam(value = "Email", required = true) @PathVariable String email) {
        logger.debug("REST request to get author by email: {}", email);
        return authorService.getAuthorByEmail(email)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Author", "email", email));
    }

    @GetMapping
    @ApiOperation(value = "Get all authors", notes = "Retrieves all authors with pagination")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "Page number (0-based)", dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "size", value = "Page size", dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "sort", value = "Sort field,direction (e.g., lastName,asc)", dataType = "string", paramType = "query")
    })
    public ResponseEntity<Page<AuthorDTO>> getAllAuthors(Pageable pageable) {
        logger.debug("REST request to get all authors");
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<AuthorDTO> authors = authorService.getAllAuthors(validatedPageable);
        return ResponseEntity.ok(authors);
    }

    @GetMapping("/search")
    @ApiOperation(value = "Search authors", notes = "Search authors by first name, last name, or pen name")
    public ResponseEntity<Page<AuthorDTO>> searchAuthors(
            @ApiParam(value = "Search keyword", required = true) @RequestParam String q,
            Pageable pageable) {
        logger.debug("REST request to search authors with keyword: {}", q);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<AuthorDTO> authors = authorService.searchAuthorsByName(q, validatedPageable);
        return ResponseEntity.ok(authors);
    }

    @GetMapping("/nationality/{nationality}")
    @ApiOperation(value = "Get authors by nationality", notes = "Retrieves all authors of a specific nationality")
    public ResponseEntity<Page<AuthorDTO>> getAuthorsByNationality(
            @ApiParam(value = "Nationality", required = true) @PathVariable String nationality,
            Pageable pageable) {
        logger.debug("REST request to get authors by nationality: {}", nationality);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<AuthorDTO> authors = authorService.getAuthorsByNationality(nationality, validatedPageable);
        return ResponseEntity.ok(authors);
    }

    @GetMapping("/genre/{genre}")
    @ApiOperation(value = "Get authors by genre", notes = "Retrieves all authors who write in a specific genre")
    public ResponseEntity<Page<AuthorDTO>> getAuthorsByGenre(
            @ApiParam(value = "Genre", required = true) @PathVariable String genre,
            Pageable pageable) {
        logger.debug("REST request to get authors by genre: {}", genre);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<AuthorDTO> authors = authorService.getAuthorsByGenre(genre, validatedPageable);
        return ResponseEntity.ok(authors);
    }

    @GetMapping("/living")
    @ApiOperation(value = "Get living authors", notes = "Retrieves all living authors (no death date)")
    public ResponseEntity<Page<AuthorDTO>> getLivingAuthors(Pageable pageable) {
        logger.debug("REST request to get living authors");
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<AuthorDTO> authors = authorService.getLivingAuthors(validatedPageable);
        return ResponseEntity.ok(authors);
    }

    @GetMapping("/prolific")
    @ApiOperation(value = "Get most prolific authors", notes = "Retrieves authors with the most books")
    public ResponseEntity<Page<AuthorDTO>> getMostProlificAuthors(Pageable pageable) {
        logger.debug("REST request to get most prolific authors");
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<AuthorDTO> authors = authorService.getMostProlificAuthors(validatedPageable);
        return ResponseEntity.ok(authors);
    }

    @GetMapping("/category/{categoryId}")
    @ApiOperation(value = "Get authors by book category", notes = "Retrieves authors who have written books in a category")
    public ResponseEntity<Page<AuthorDTO>> getAuthorsByBookCategory(
            @ApiParam(value = "Category ID", required = true) @PathVariable Long categoryId,
            Pageable pageable) {
        logger.debug("REST request to get authors by category ID: {}", categoryId);
        Pageable validatedPageable = PageableUtils.validatePageable(pageable);
        Page<AuthorDTO> authors = authorService.getAuthorsByBookCategory(categoryId, validatedPageable);
        return ResponseEntity.ok(authors);
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "Delete an author", notes = "Soft deletes an author by ID")
    @ApiResponses({
            @ApiResponse(code = 204, message = "Author deleted successfully"),
            @ApiResponse(code = 404, message = "Author not found")
    })
    public ResponseEntity<Void> deleteAuthor(
            @ApiParam(value = "Author ID", required = true) @PathVariable Long id) {
        logger.info("REST request to delete author ID: {}", id);
        authorService.deleteAuthor(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @ApiOperation(value = "Restore a deleted author", notes = "Restores a soft-deleted author")
    public ResponseEntity<AuthorDTO> restoreAuthor(
            @ApiParam(value = "Author ID", required = true) @PathVariable Long id) {
        logger.info("REST request to restore author ID: {}", id);
        AuthorDTO restoredAuthor = authorService.restoreAuthor(id);
        return ResponseEntity.ok(restoredAuthor);
    }

    @PostMapping("/batch")
    @ApiOperation(value = "Get authors by IDs", notes = "Retrieves multiple authors by their IDs")
    public ResponseEntity<List<AuthorDTO>> getAuthorsByIds(@RequestBody List<Long> ids) {
        logger.debug("REST request to get authors by IDs: {}", ids);
        List<AuthorDTO> authors = authorService.getAuthorsByIds(ids);
        return ResponseEntity.ok(authors);
    }

    @GetMapping("/check-email")
    @ApiOperation(value = "Check email availability", notes = "Checks if an email is already in use")
    public ResponseEntity<Boolean> checkEmailExists(
            @ApiParam(value = "Email to check", required = true) @RequestParam String email) {
        boolean exists = authorService.emailExists(email);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/count")
    @ApiOperation(value = "Count authors", notes = "Returns the total number of authors")
    public ResponseEntity<Long> countAuthors() {
        return ResponseEntity.ok(authorService.countAllAuthors());
    }

    @GetMapping("/{id}/book-count")
    @ApiOperation(value = "Count books by author", notes = "Returns the number of books by an author")
    public ResponseEntity<Long> countBooksByAuthor(
            @ApiParam(value = "Author ID", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(authorService.countBooksByAuthor(id));
    }
}
