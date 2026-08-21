package com.aquatrack.user.mapper;

import com.aquatrack.user.entity.User;
import com.aquatrack.auth.dto.request.PlantOwnerRegisterRequest;
import com.aquatrack.auth.dto.request.RegisterRequest;
import com.aquatrack.auth.dto.response.LoginResponse;
import com.aquatrack.auth.dto.response.UserResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    User toEntity(RegisterRequest request);
    User toEntity(PlantOwnerRegisterRequest request);
    UserResponse toUserResponse(User user);
    LoginResponse toLoginResponse(User user);
}
