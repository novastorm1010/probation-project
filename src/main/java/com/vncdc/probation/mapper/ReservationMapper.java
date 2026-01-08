package com.vncdc.probation.mapper;


import com.vncdc.probation.dto.ReservationDTO;
import com.vncdc.probation.model.Reservation;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    ReservationDTO toDto(Reservation entity);

    Reservation toEntity(ReservationDTO dto);
}
