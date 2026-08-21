package com.aquatrack.auth.dto.response;

import java.time.LocalDateTime;

public record UserResponse(Long id,
                           String username,
                           String email,
                           LocalDateTime createdAt) {}
