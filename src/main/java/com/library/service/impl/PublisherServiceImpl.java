package com.library.service.impl;

import com.library.dto.PublisherDTO;
import com.library.entity.Publisher;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.PublisherMapper;
import com.library.repository.PublisherRepository;
import com.library.service.PublisherService;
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
 * Implementation of the PublisherService interface.
 * 
 * Provides business logic for publisher management operations.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Service
@Transactional
public class PublisherServiceImpl implements PublisherService {

    private static final Logger logger = LoggerFactory.getLogger(PublisherServiceImpl.class);

    private final PublisherRepository publisherRepository;
    private final PublisherMapper publisherMapper;

    public PublisherServiceImpl(PublisherRepository publisherRepository, PublisherMapper publisherMapper) {
        this.publisherRepository = publisherRepository;
        this.publisherMapper = publisherMapper;
    }

    @Override
    public PublisherDTO createPublisher(PublisherDTO publisherDTO) {
        logger.info("Creating new publisher: {}", publisherDTO.getName());
        
        if (publisherRepository.existsByCode(publisherDTO.getCode())) {
            throw new DuplicateResourceException("Publisher", "code", publisherDTO.getCode());
        }

        Publisher publisher = publisherMapper.toEntity(publisherDTO);
        Publisher savedPublisher = publisherRepository.save(publisher);
        
        logger.info("Publisher created successfully with ID: {}", savedPublisher.getId());
        return publisherMapper.toDTO(savedPublisher);
    }

    @Override
    public PublisherDTO updatePublisher(Long id, PublisherDTO publisherDTO) {
        logger.info("Updating publisher with ID: {}", id);
        
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher", "id", id));

        // Check code uniqueness if being updated
        if (publisherDTO.getCode() != null && !publisherDTO.getCode().equals(publisher.getCode())) {
            if (publisherRepository.existsByCode(publisherDTO.getCode())) {
                throw new DuplicateResourceException("Publisher", "code", publisherDTO.getCode());
            }
        }

        publisherMapper.updateEntityFromDTO(publisherDTO, publisher);
        Publisher updatedPublisher = publisherRepository.save(publisher);
        
        logger.info("Publisher updated successfully with ID: {}", id);
        return publisherMapper.toDTO(updatedPublisher);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PublisherDTO> getPublisherById(Long id) {
        return publisherRepository.findById(id)
                .filter(Publisher::getIsActive)
                .map(publisherMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PublisherDTO> getPublisherByCode(String code) {
        return publisherRepository.findByCode(code)
                .filter(Publisher::getIsActive)
                .map(publisherMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PublisherDTO> getAllPublishers(Pageable pageable) {
        return publisherRepository.findByIsActiveTrue(pageable)
                .map(publisherMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PublisherDTO> getActivePublishers(Pageable pageable) {
        return publisherRepository.findActivePublishers(pageable)
                .map(publisherMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PublisherDTO> searchPublishers(String keyword, Pageable pageable) {
        return publisherRepository.searchPublishers(keyword, pageable)
                .map(publisherMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PublisherDTO> getPublishersByCountry(String country, Pageable pageable) {
        return publisherRepository.findByCountryIgnoreCase(country, pageable)
                .map(publisherMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PublisherDTO> getPublishersByCity(String city, Pageable pageable) {
        return publisherRepository.findByCityIgnoreCase(city, pageable)
                .map(publisherMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PublisherDTO> getPublishersByType(String type, Pageable pageable) {
        Publisher.PublisherType publisherType = Publisher.PublisherType.valueOf(type.toUpperCase());
        return publisherRepository.findByPublisherType(publisherType, pageable)
                .map(publisherMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PublisherDTO> getPublishersBySpecialization(String specialization, Pageable pageable) {
        return publisherRepository.findBySpecializationContainingIgnoreCase(specialization, pageable)
                .map(publisherMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PublisherDTO> getMostProlificPublishers(Pageable pageable) {
        return publisherRepository.findMostProlificPublishers(pageable)
                .map(publisherMapper::toDTO);
    }

    @Override
    public void deletePublisher(Long id) {
        logger.info("Soft deleting publisher with ID: {}", id);
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher", "id", id));
        publisher.softDelete();
        publisherRepository.save(publisher);
        logger.info("Publisher soft deleted successfully with ID: {}", id);
    }

    @Override
    public PublisherDTO restorePublisher(Long id) {
        logger.info("Restoring publisher with ID: {}", id);
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher", "id", id));
        publisher.restore();
        Publisher restoredPublisher = publisherRepository.save(publisher);
        logger.info("Publisher restored successfully with ID: {}", id);
        return publisherMapper.toDTO(restoredPublisher);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean codeExists(String code) {
        return publisherRepository.existsByCode(code);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllCountries() {
        return publisherRepository.findAllCountries();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllCities() {
        return publisherRepository.findAllCities();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PublisherDTO> getPublishersByIds(List<Long> ids) {
        return publisherRepository.findByIdIn(ids).stream()
                .filter(Publisher::getIsActive)
                .map(publisherMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public long countAllPublishers() {
        return publisherRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countBooksByPublisher(Long publisherId) {
        return publisherRepository.countBooksByPublisher(publisherId);
    }
}
