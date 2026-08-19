package com.aquatrack.security.jwt;

import com.aquatrack.cache.CacheNames;
import com.aquatrack.exception.UnauthorizedException;
import com.aquatrack.repository.UserRepository;
import com.aquatrack.security.dto.response.UserAuthResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthUserProvider {

    private final UserRepository userRepository;

    @Cacheable(value = CacheNames.AUTH_USER, key = "#id")
    public UserAuthResponse getAuthUser(Long id){
        return userRepository.getAuthUserById(id)
                .orElseThrow(()-> new UnauthorizedException("Invalid User"));
    }
}
