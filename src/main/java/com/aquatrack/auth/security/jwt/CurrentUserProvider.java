package com.aquatrack.auth.security.jwt;

import com.aquatrack.common.enums.UserRole;
import com.aquatrack.common.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {

    public UserPrincipal getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()||
                !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new UnauthorizedException("Authentication not found");
        }
        return principal;
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    public boolean isPlantOwner() {
        return getCurrentUser().getRole().equals(UserRole.PLANT_OWNER.name());
    }

    public boolean isCustomer() {
        return getCurrentUser().getRole().equals(UserRole.CUSTOMER.name());
    }

    public boolean isAdmin() {
        return getCurrentUser().getRole().equals(UserRole.ADMIN.name());
    }
}
