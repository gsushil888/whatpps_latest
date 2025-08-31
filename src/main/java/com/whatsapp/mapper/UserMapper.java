package com.whatsapp.mapper;

import com.whatsapp.dto.UserDto;
import com.whatsapp.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);
    
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "sessions", ignore = true)
    @Mapping(target = "otps", ignore = true)
    UserDto toDto(User user);
    
    @Mapping(target = "sessions", ignore = true)
    @Mapping(target = "otps", ignore = true)
    User toEntity(UserDto userDto);
}