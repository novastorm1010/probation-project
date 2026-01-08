package com.vncdc.probation.mapper;

import com.vncdc.probation.dto.UserDTO;
import com.vncdc.probation.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDTO toDto(User entity);

    User toEntity(UserDTO dto);
}
