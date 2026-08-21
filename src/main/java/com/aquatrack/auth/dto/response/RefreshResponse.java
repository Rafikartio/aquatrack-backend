package com.aquatrack.auth.dto.response;

public record RefreshResponse(String accessToken,
                              String refreshToken) {}
