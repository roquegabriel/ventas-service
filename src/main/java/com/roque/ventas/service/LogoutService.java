package com.roque.ventas.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.roque.ventas.entity.BlacklistedToken;
import com.roque.ventas.repository.BlacklistRepository;
import com.roque.ventas.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LogoutService {

    private final BlacklistRepository blacklistRepository;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public void logout(String token) {
        // 1) Blacklist del access token
        LocalDateTime expiration = jwtService.getExpiration(token);

        blacklistRepository.save(
                BlacklistedToken.builder()
                        .token(token)
                        .expiration(expiration)
                        .build()
        );

        // 2) Revocar todos los refresh tokens del usuario
        String username = jwtService.obtenerUsername(token);
        refreshTokenService.revocarTodosPorUsuario(username);
    }

    public boolean isBlacklisted(String token) {
        return blacklistRepository.existsById(token);
    }
}

