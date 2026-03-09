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

    public void logout(String token) {
        LocalDateTime expiration = jwtService.getExpiration(token);

        blacklistRepository.save(
                BlacklistedToken.builder()
                        .token(token)
                        .expiration(expiration)
                        .build()
        );
    }

    public boolean isBlacklisted(String token) {
        return blacklistRepository.existsById(token);
    }
}
