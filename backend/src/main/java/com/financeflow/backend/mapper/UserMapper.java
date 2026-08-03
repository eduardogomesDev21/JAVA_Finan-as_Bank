package com.financeflow.backend.mapper;

import com.financeflow.backend.dto.UserProfileResponse;
import com.financeflow.backend.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    UserProfileResponse toProfileResponse(User user);
}
