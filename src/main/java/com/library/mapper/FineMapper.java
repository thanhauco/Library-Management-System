package com.library.mapper;

import com.library.dto.FineDTO;
import com.library.entity.Fine;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for Fine entity and DTOs.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface FineMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "userFullName", source = "user.firstName", qualifiedByName = "toUserFullName")
    @Mapping(target = "loanId", source = "loan.id")
    @Mapping(target = "bookTitle", source = "loan.book.title")
    @Mapping(target = "waivedByUsername", source = "waivedBy.username")
    @Mapping(target = "outstandingBalance", expression = "java(fine.getOutstandingBalance())")
    @Mapping(target = "isFullyPaid", expression = "java(fine.isFullyPaid())")
    @Mapping(target = "isOverdue", expression = "java(fine.isOverdue())")
    FineDTO toDTO(Fine fine);

    List<FineDTO> toDTOList(List<Fine> fines);

    @Named("toUserFullName")
    default String toUserFullName(String firstName) {
        return firstName;
    }

    @AfterMapping
    default void setUserFullName(@MappingTarget FineDTO dto, Fine fine) {
        if (fine.getUser() != null) {
            dto.setUserFullName(fine.getUser().getFullName());
        }
    }
}
