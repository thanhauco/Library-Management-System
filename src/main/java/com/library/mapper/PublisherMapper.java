package com.library.mapper;

import com.library.dto.PublisherDTO;
import com.library.entity.Publisher;
import org.mapstruct.*;

import java.time.LocalDate;
import java.util.List;

/**
 * MapStruct mapper for Publisher entity and DTOs.
 * 
 * Handles conversion between Publisher entities and PublisherDTOs
 * for API requests and responses.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PublisherMapper {

    /**
     * Converts a Publisher entity to PublisherDTO.
     * 
     * @param publisher the Publisher entity
     * @return PublisherDTO with all publisher information
     */
    @Mapping(target = "bookCount", expression = "java(publisher.getBookCount())")
    @Mapping(target = "yearsInBusiness", expression = "java(calculateYearsInBusiness(publisher))")
    PublisherDTO toDTO(Publisher publisher);

    /**
     * Converts a list of Publisher entities to a list of PublisherDTOs.
     * 
     * @param publishers list of Publisher entities
     * @return list of PublisherDTOs
     */
    List<PublisherDTO> toDTOList(List<Publisher> publishers);

    /**
     * Converts a PublisherDTO to a Publisher entity.
     * Used for creating new publishers.
     * 
     * @param dto the PublisherDTO
     * @return Publisher entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "books", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    Publisher toEntity(PublisherDTO dto);

    /**
     * Updates an existing Publisher entity from a PublisherDTO.
     * Only non-null fields in the DTO are applied.
     * 
     * @param dto the PublisherDTO with updates
     * @param publisher the Publisher entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "books", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(PublisherDTO dto, @MappingTarget Publisher publisher);

    /**
     * Creates a summary DTO with minimal information for dropdowns.
     * 
     * @param publisher the Publisher entity
     * @return PublisherDTO with essential fields only
     */
    @Named("toSummaryDTO")
    @Mapping(target = "description", ignore = true)
    @Mapping(target = "address", ignore = true)
    @Mapping(target = "phone", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "websiteUrl", ignore = true)
    @Mapping(target = "logoUrl", ignore = true)
    @Mapping(target = "specialization", ignore = true)
    @Mapping(target = "notes", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "bookCount", expression = "java(publisher.getBookCount())")
    @Mapping(target = "yearsInBusiness", expression = "java(calculateYearsInBusiness(publisher))")
    PublisherDTO toSummaryDTO(Publisher publisher);

    /**
     * Converts a list of Publisher entities to a list of summary DTOs.
     * 
     * @param publishers list of Publisher entities
     * @return list of summary PublisherDTOs
     */
    @IterableMapping(qualifiedByName = "toSummaryDTO")
    List<PublisherDTO> toSummaryDTOList(List<Publisher> publishers);

    /**
     * Calculates years in business from founded date.
     * 
     * @param publisher the Publisher entity
     * @return years in business or null if no founded date
     */
    default Integer calculateYearsInBusiness(Publisher publisher) {
        if (publisher == null || publisher.getFoundedDate() == null) {
            return null;
        }
        return LocalDate.now().getYear() - publisher.getFoundedDate().getYear();
    }

    /**
     * After mapping callback to set derived properties.
     * 
     * @param publisher the source Publisher entity
     * @param dto the target PublisherDTO
     */
    @AfterMapping
    default void afterMapping(Publisher publisher, @MappingTarget PublisherDTO dto) {
        if (publisher != null) {
            dto.setBookCount(publisher.getBookCount());
            dto.setYearsInBusiness(calculateYearsInBusiness(publisher));
        }
    }
}
