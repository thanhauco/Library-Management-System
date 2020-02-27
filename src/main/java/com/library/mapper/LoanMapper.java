package com.library.mapper;

import com.library.dto.LoanDTO;
import com.library.entity.Loan;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for Loan entity and DTOs.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface LoanMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "userFullName", source = "user.firstName", qualifiedByName = "toUserFullName")
    @Mapping(target = "bookId", source = "book.id")
    @Mapping(target = "bookIsbn", source = "book.isbn")
    @Mapping(target = "bookTitle", source = "book.title")
    @Mapping(target = "issuedByUsername", source = "issuedBy.username")
    @Mapping(target = "returnedToUsername", source = "returnedTo.username")
    @Mapping(target = "daysUntilDue", expression = "java(loan.getDaysUntilDue())")
    @Mapping(target = "isOverdue", expression = "java(loan.isOverdue())")
    @Mapping(target = "canRenew", expression = "java(loan.canRenew())")
    LoanDTO toDTO(Loan loan);

    List<LoanDTO> toDTOList(List<Loan> loans);

    @Named("toUserFullName")
    default String toUserFullName(String firstName) {
        return firstName; // Will be populated via AfterMapping
    }

    @AfterMapping
    default void setUserFullName(@MappingTarget LoanDTO dto, Loan loan) {
        if (loan.getUser() != null) {
            dto.setUserFullName(loan.getUser().getFullName());
        }
    }
}
