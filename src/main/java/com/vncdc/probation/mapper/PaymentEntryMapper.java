package com.vncdc.probation.mapper;


import com.vncdc.probation.dto.PaymentEntryDTO;
import com.vncdc.probation.model.PaymentEntry;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface PaymentEntryMapper {

    PaymentEntryDTO toDto(PaymentEntry entity);

    PaymentEntry toEntity(PaymentEntryDTO dto);
}