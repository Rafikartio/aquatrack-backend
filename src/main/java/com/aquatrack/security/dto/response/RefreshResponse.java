package com.aquatrack.security.dto.response;

public record RefreshResponse(String accessToken,
                              String refreshToken) {}
