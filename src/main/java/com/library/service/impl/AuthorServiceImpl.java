package com.library.service.impl;

import com.library.dto.AuthorDTO;
import com.library.entity.Author;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.AuthorMapper;
import com.library.repository.AuthorRepository;
import com.library.service.AuthorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of the AuthorService interface.
 * 
 * Provides business logic for author management operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
@Transactional
public class AuthorServiceImpl implements AuthorService {

    private static final Logger logger = LoggerFactory.getLogger(AuthorServiceImpl.class);

    private final AuthorRepository authorRepository;
    private final AuthorMapper authorMapper;

    public AuthorServiceImpl(AuthorRepository authorRepository, AuthorMapper authorMapper) {
        this.authorRepository = authorRepository;
        this.authorMapper = authorMapper;
    }

    @Override
    public AuthorDTO createAuthor(AuthorDTO authorDTO) {
        logger.info("Creating new author: {} {}", authorDTO.getFirstName(), authorDTO.getLastName());
        
        if (authorDTO.getEmail() != null && authorRepository.existsByEmail(authorDTO.getEmail())) {
            throw new DuplicateResourceException("Author", "email", authorDTO.getEmail());
        }

        Author author = authorMapper.toEntity(authorDTO);
        Author savedAuthor = authorRepository.save(author);
        
        logger.info("Author created successfully with ID: {}", savedAuthor.getId());
        return authorMapper.toDTO(savedAuthor);
    }

    @Override
    public AuthorDTO updateAuthor(Long id, AuthorDTO authorDTO) {
        logger.info("Updating author with ID: {}", id);
        
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author", "id", id));

        // Check email uniqueness if being updated
        if (authorDTO.getEmail() != null && !authorDTO.getEmail().equals(author.getEmail())) {
            if (authorRepository.existsByEmail(authorDTO.getEmail())) {
                throw new DuplicateResourceException("Author", "email", authorDTO.getEmail());
            }
        }

        authorMapper.updateEntityFromDTO(authorDTO, author);
        Author updatedAuthor = authorRepository.save(author);
        
        logger.info("Author updated successfully with ID: {}", id);
        return authorMapper.toDTO(updatedAuthor);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuthorDTO> getAuthorById(Long id) {
        return authorRepository.findById(id)
                .filter(Author::getIsActive)
                .map(authorMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuthorDTO> getAuthorByEmail(String email) {
        return authorRepository.findByEmail(email)
                .filter(Author::getIsActive)
                .map(authorMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuthorDTO> getAllAuthors(Pageable pageable) {
        return authorRepository.findByIsActiveTrue(pageable)
                .map(authorMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuthorDTO> searchAuthorsByName(String keyword, Pageable pageable) {
        return authorRepository.searchByName(keyword, pageable)
                .map(authorMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuthorDTO> getAuthorsByNationality(String nationality, Pageable pageable) {
        return authorRepository.findByNationalityIgnoreCase(nationality, pageable)
                .map(authorMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuthorDTO> getAuthorsByGenre(String genre, Pageable pageable) {
        return authorRepository.findByPrimaryGenreContainingIgnoreCase(genre, pageable)
                .map(authorMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuthorDTO> getLivingAuthors(Pageable pageable) {
        return authorRepository.findLivingAuthors(pageable)
                .map(authorMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuthorDTO> getMostProlificAuthors(Pageable pageable) {
        return authorRepository.findMostProlificAuthors(pageable)
                .map(authorMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuthorDTO> getAuthorsByBookCategory(Long categoryId, Pageable pageable) {
        return authorRepository.findAuthorsByBookCategory(categoryId, pageable)
                .map(authorMapper::toDTO);
    }

    @Override
    public void deleteAuthor(Long id) {
        logger.info("Soft deleting author with ID: {}", id);
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author", "id", id));
        author.softDelete();
        authorRepository.save(author);
        logger.info("Author soft deleted successfully with ID: {}", id);
    }

    @Override
    public AuthorDTO restoreAuthor(Long id) {
        logger.info("Restoring author with ID: {}", id);
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author", "id", id));
        author.restore();
        Author restoredAuthor = authorRepository.save(author);
        logger.info("Author restored successfully with ID: {}", id);
        return authorMapper.toDTO(restoredAuthor);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return authorRepository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuthorDTO> getAuthorsByIds(List<Long> ids) {
        return authorRepository.findByIdIn(ids).stream()
                .filter(Author::getIsActive)
                .map(authorMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public long countAllAuthors() {
        return authorRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countBooksByAuthor(Long authorId) {
        return authorRepository.countBooksByAuthor(authorId);
    }
}
