package com.vncdc.probation.mapper;

import com.vncdc.probation.dto.ReservationLogDTO;
import com.vncdc.probation.model.ReservationLog;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ReservationLogMapper {

    ReservationLogDTO toDto(ReservationLog entity);

    ReservationLog toEntity(ReservationLogDTO dto);
}
