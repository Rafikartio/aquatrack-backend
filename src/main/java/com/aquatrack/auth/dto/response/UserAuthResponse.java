package com.aquatrack.auth.dto.response;

import com.aquatrack.common.enums.AccountStatus;
import com.aquatrack.common.enums.UserRole;

public record UserAuthResponse(Long id,
                               String username,
                               UserRole role,
                               AccountStatus accountStatus) {}
