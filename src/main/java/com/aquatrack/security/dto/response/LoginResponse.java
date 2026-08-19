package com.aquatrack.security.dto.response;

import com.aquatrack.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {

    private Long id;
    private String username;
    private String email;
    private UserRole role;
    private String accessToken;
    private String refreshToken;
}
