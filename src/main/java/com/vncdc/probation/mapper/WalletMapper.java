package com.vncdc.probation.mapper;

import com.vncdc.probation.dto.WalletDTO;
import com.vncdc.probation.model.Wallet;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WalletMapper {

    WalletDTO toDto(Wallet entity);

    Wallet toEntity(WalletDTO dto);
}
