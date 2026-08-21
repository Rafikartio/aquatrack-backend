package com.aquatrack.auth.security.jwt;

import com.aquatrack.common.enums.AccountStatus;
import com.aquatrack.common.exception.UnauthorizedException;
import com.aquatrack.auth.dto.response.UserAuthResponse;
import com.aquatrack.auth.security.service.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAccessDeniedHandler jwtAccessDenied;
    private final AuthUserProvider authUserProvider;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {


        String uri = request.getRequestURI();
        if(uri.startsWith("/api/auth")){
            filterChain.doFilter(request, response);
            log.info("No Authentication required");
            return;
        }

        String header = request.getHeader("Authorization");
        if(header == null || !header.startsWith("Bearer ")){
            log.info("Authorization header Not found");
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);

        try{
            String username = jwtService.extractUserName(token);
            Long userId = jwtService.extractUserId(token);
            String role = jwtService.extractRole(token);

            if(username == null || userId==null || role==null)
                throw new UnauthorizedException("Token is not valid");

            validateUser(authUserProvider.getAuthUser(userId));

            var userPrincipal = UserPrincipal.builder()
                    .id(userId)
                    .username(username)
                    .role(role).build();

            var Authentication =
                    new UsernamePasswordAuthenticationToken
                            (userPrincipal, null, userPrincipal.getAuthorities());

            SecurityContextHolder.getContext().setAuthentication(Authentication);
            log.info("Authentication Success");
            filterChain.doFilter(request, response);

        }catch (ExpiredJwtException e){
            jwtAuthenticationEntryPoint.commence(request,response,
                    new UnauthorizedException("Expired JWT Token"));
        }catch (JwtException e){
            jwtAccessDenied.handle(request,response,
                    new AccessDeniedException("Access Denied"));
        }catch (UnauthorizedException e){
            jwtAuthenticationEntryPoint.commence(request,response,
                    new UnauthorizedException(e.getMessage()));
        }
    }

    private void validateUser(UserAuthResponse user){
        if(user.accountStatus() != AccountStatus.ACTIVE)
            throw new UnauthorizedException("User account is not active");
    }

}
