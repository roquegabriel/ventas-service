package com.roque.ventas.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.roque.ventas.dto.request.LoginRequest;
import com.roque.ventas.dto.request.RefreshRequestDTO;
import com.roque.ventas.dto.response.AuthResponseDTO;
import com.roque.ventas.entity.RefreshToken;
import com.roque.ventas.entity.Usuario;
import com.roque.ventas.infrastructure.audit.AuditoriaEventoService;
import com.roque.ventas.repository.UsuarioRepository;
import com.roque.ventas.security.JwtService;
import com.roque.ventas.service.LogoutService;
import com.roque.ventas.service.RefreshTokenService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final LogoutService logoutService;
    private final RefreshTokenService refreshTokenService;
    private final AuditoriaEventoService auditoriaEventoService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody LoginRequest request, HttpServletRequest http) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        Usuario usuario = usuarioRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String accessToken = jwtService.generarAccessToken(usuario.getUsername(), usuario.getRol());
        RefreshToken refreshToken = refreshTokenService.crearRefreshToken(usuario.getUsername());

        auditoriaEventoService.registrarEvento(
                usuario.getUsername(),
                "LOGIN",
                http,
                "Inicio de sesión exitoso"
        );

        AuthResponseDTO response = new AuthResponseDTO();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken.getToken());

        return ResponseEntity.ok(response);
    }


    
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body("Token no encontrado");
        }

        String token = authHeader.substring(7);
        String username = jwtService.obtenerUsername(token);

        logoutService.logout(token);

        auditoriaEventoService.registrarEvento(
                username,
                "LOGOUT",
                request,
                "Logout exitoso"
        );

        return ResponseEntity.ok("Logout exitoso");
    }


    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh(@RequestBody RefreshRequestDTO request, HttpServletRequest http) {

        RefreshToken refreshToken = refreshTokenService.validarRefreshToken(request.getRefreshToken());

        refreshTokenService.revocar(refreshToken);

        String username = refreshToken.getUsername();
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String newAccessToken = jwtService.generarAccessToken(usuario.getUsername(), usuario.getRol());
        RefreshToken newRefreshToken = refreshTokenService.crearRefreshToken(usuario.getUsername());

        auditoriaEventoService.registrarEvento(
                username,
                "REFRESH_TOKEN",
                http,
                "Refresh token generado"
        );

        AuthResponseDTO response = new AuthResponseDTO();
        response.setAccessToken(newAccessToken);
        response.setRefreshToken(newRefreshToken.getToken());

        return ResponseEntity.ok(response);
    }


}
