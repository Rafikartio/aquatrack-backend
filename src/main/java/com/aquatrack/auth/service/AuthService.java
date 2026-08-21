package com.aquatrack.auth.service;

import com.aquatrack.auth.security.service.JwtService;
import com.aquatrack.user.entity.User;
import com.aquatrack.common.enums.UserRole;
import com.aquatrack.common.exception.UnauthorizedException;
import com.aquatrack.common.exception.UserAlreadyExistException;
import com.aquatrack.user.mapper.UserMapper;
import com.aquatrack.user.repository.UserRepository;
import com.aquatrack.auth.dto.request.LoginRequest;
import com.aquatrack.auth.dto.request.PlantOwnerRegisterRequest;
import com.aquatrack.auth.dto.request.RegisterRequest;
import com.aquatrack.auth.dto.response.LoginResponse;
import com.aquatrack.auth.dto.response.UserResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public UserResponse registerCustomer(RegisterRequest request) {
        checkAlreadyExist(request.getUsername(), request.getEmail());
        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        User saved = userRepository.save(user);
        log.info("User {} registered successfully as customer", user.getUsername());

        return userMapper.toUserResponse(saved);
    }

    @Transactional
    public UserResponse registerPlantOwner(PlantOwnerRegisterRequest request) {
        checkAlreadyExist(request.getUsername(), request.getEmail());
        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.PLANT_OWNER);
        User saved = userRepository.save(user);
        log.info("User {} registered successfully as plant owner", user.getUsername());

        return  userMapper.toUserResponse(saved);
    }


    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        authenticate(request.username(), request.password());
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new UnauthorizedException("Invalid username"));
        LoginResponse response = userMapper.toLoginResponse(user);
        response.setAccessToken(jwtService.generateToken(user));
        response.setRefreshToken(refreshTokenService.generateRefreshToken(user));
        log.info("Login Successfully {}", user.getUsername());
        return response;
    }


    private void authenticate(String username, String password) {
        try {
            var auth = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(username, password));
            SecurityContextHolder.getContext().setAuthentication(auth);
            log.info("Authentication Successfully done {} ", username);
        } catch (DisabledException e) {
            throw new UnauthorizedException("Please verify your email");
        } catch (LockedException e) {
            throw new UnauthorizedException("Your account is not active");
        } catch (BadCredentialsException e) {
            throw new UnauthorizedException("Invalid username or password");
        }
    }

    private void checkAlreadyExist(String username, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistException(username + " username Already Exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistException("This Email already exists");
        }
    }

}