package com.aquatrack.mapper;

import com.aquatrack.entity.User;
import com.aquatrack.security.dto.request.RegisterRequest;
import com.aquatrack.security.dto.response.LoginResponse;
import com.aquatrack.security.dto.response.UserResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    User toEntity(RegisterRequest request);
    UserResponse toUserResponse(User user);
    LoginResponse toLoginResponse(User user);
}
