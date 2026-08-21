package com.aquatrack.auth.controller;

import com.aquatrack.auth.dto.request.LoginRequest;
import com.aquatrack.auth.dto.request.PlantOwnerRegisterRequest;
import com.aquatrack.auth.dto.request.RefreshTokenRequest;
import com.aquatrack.auth.dto.request.RegisterRequest;
import com.aquatrack.auth.dto.response.LoginResponse;
import com.aquatrack.auth.dto.response.RefreshResponse;
import com.aquatrack.auth.dto.response.UserResponse;
import com.aquatrack.auth.service.AuthService;
import com.aquatrack.auth.service.RefreshTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/register/customer")
    public ResponseEntity<UserResponse> registerCustomer(
            @Valid @RequestBody
            RegisterRequest request) {

        log.info("Received request to register with username {}", request.getUsername());
        UserResponse response = authService.registerCustomer(request);
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/register/plant-owner")
    public ResponseEntity<UserResponse> registerPlantOwner(
            @Valid @RequestBody PlantOwnerRegisterRequest request) {

        log.info("Received request to register plant owner with username {}", request.getUsername());
        UserResponse response = authService.registerPlantOwner(request);
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody
                                               LoginRequest loginRequest) {

        log.info("Received Request to login user");
        LoginResponse response = authService.login(loginRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<RefreshResponse> refresh(@RequestBody RefreshTokenRequest refreshToken) {

        log.info("Received Request to refresh token");
        RefreshResponse response =
                refreshTokenService.generateNewTokens(refreshToken.refreshToken());
        return ResponseEntity.ok(response);
    }

}