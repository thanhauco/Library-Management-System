package com.library.mapper;

import com.library.dto.ReservationDTO;
import com.library.entity.Reservation;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for Reservation entity and DTOs.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ReservationMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "userFullName", source = "user.firstName", qualifiedByName = "toUserFullName")
    @Mapping(target = "bookId", source = "book.id")
    @Mapping(target = "bookIsbn", source = "book.isbn")
    @Mapping(target = "bookTitle", source = "book.title")
    @Mapping(target = "isReady", expression = "java(reservation.getStatus() == com.library.entity.Reservation.ReservationStatus.READY)")
    @Mapping(target = "daysUntilExpiry", expression = "java(reservation.getDaysUntilExpiry())")
    ReservationDTO toDTO(Reservation reservation);

    List<ReservationDTO> toDTOList(List<Reservation> reservations);

    @Named("toUserFullName")
    default String toUserFullName(String firstName) {
        return firstName;
    }

    @AfterMapping
    default void setUserFullName(@MappingTarget ReservationDTO dto, Reservation reservation) {
        if (reservation.getUser() != null) {
            dto.setUserFullName(reservation.getUser().getFullName());
        }
    }
}
