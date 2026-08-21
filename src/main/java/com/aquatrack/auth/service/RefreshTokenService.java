package com.aquatrack.auth.service;

import com.aquatrack.auth.security.service.JwtService;
import com.aquatrack.user.entity.User;
import com.aquatrack.common.exception.UnauthorizedException;
import com.aquatrack.auth.dto.response.RefreshResponse;
import com.aquatrack.auth.enity.RefreshToken;
import com.aquatrack.auth.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    public String generateRefreshToken(User user) {
        revokeOldTokens(user.getId());
        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .expiredAt(LocalDateTime.now().plusDays(7))
                .user(user)
                .build();
        return  refreshTokenRepository.save(refreshToken).getToken();
    }


    public RefreshResponse generateNewTokens(String token) {
        RefreshToken refreshToken = verifyRefreshToken(token);
        User user = refreshToken.getUser();
        String newRefreshToken = generateRefreshToken(user);
        String newAccessToken = jwtService.generateToken(user);
        log.info("New Refresh Token and access token generated");
        return new RefreshResponse(newAccessToken, newRefreshToken);
    }

    private RefreshToken verifyRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(()-> new UnauthorizedException("Refresh token not found"));

        if(refreshToken.isRevoked()){
            log.info("Refresh token is revoked");
            throw new UnauthorizedException("Refresh token is revoked");
        }
        if(refreshToken.getExpiredAt().isBefore(LocalDateTime.now())){
            log.info("Refresh token is expired");
            throw new UnauthorizedException("Refresh token is expired");
        }
        return refreshToken;
    }

    private void revokeOldTokens(Long userId){
        long count = refreshTokenRepository.revokeOldTokensByUserId(userId);
        log.info("Refresh tokens revoked successfully {}", count);
    }

    @Scheduled(cron = "0 0 14 * * ?")
    public void deleteOldTokens(){
        long deleteCount =
                refreshTokenRepository.
                        deleteAllByRevokedTrueAndExpiredAtBefore(LocalDateTime.now());
        log.info("Deleted {} refresh tokens", deleteCount);
    }

}
