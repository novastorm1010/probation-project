package com.vncdc.probation.mapper;

import com.vncdc.probation.dto.ParkingSpaceDTO;
import com.vncdc.probation.model.ParkingSpace;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ParkingSpaceMapper {

    ParkingSpaceDTO toDto(ParkingSpace entity);

    ParkingSpace toEntity(ParkingSpaceDTO dto);
}