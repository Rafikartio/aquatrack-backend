package com.aquatrack.security.dto.response;

import com.aquatrack.enums.AccountStatus;
import com.aquatrack.enums.UserRole;

public record UserAuthResponse(Long id,
                               String username,
                               UserRole role,
                               AccountStatus accountStatus) {}
