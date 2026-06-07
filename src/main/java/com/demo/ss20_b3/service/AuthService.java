package com.demo.ss20_b3.service;

import com.demo.ss20_b3.dto.AuthResponse;
import com.demo.ss20_b3.dto.LoginRequest;
import com.demo.ss20_b3.dto.RefreshTokenRequest;
import com.demo.ss20_b3.dto.RegisterRequest;
import com.demo.ss20_b3.entity.AppUser;
import com.demo.ss20_b3.entity.UserToken;
import com.demo.ss20_b3.repository.AppUserRepository;
import com.demo.ss20_b3.repository.UserTokenRepository;
import com.demo.ss20_b3.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AppUserRepository appUserRepository;
    private final UserTokenRepository userTokenRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    public String register(RegisterRequest request) {
        if (appUserRepository.existsByUsername(request.username())) {
            throw new RuntimeException("Username already exists");
        }
        if (appUserRepository.existsByEmail(request.email())) {
            throw new RuntimeException("Email already exists");
        }

        AppUser user = AppUser.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .email(request.email())
                .build();
        appUserRepository.save(user);

        return "Register successfully";
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        AppUser user = appUserRepository.findByUsername(request.username())
                .orElseThrow(() -> new RuntimeException("User not found"));
        String refreshToken = jwtService.generateRefreshToken(user);
        UserToken userToken = userTokenRepository.save(UserToken.builder()
                .refreshToken(refreshToken)
                .revoked(false)
                .expired(false)
                .user(user)
                .build());
        String accessToken = jwtService.generateAccessToken(user, userToken.getId());

        return new AuthResponse(accessToken, refreshToken);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        UserToken userToken = userTokenRepository.findByRefreshToken(request.refreshToken())
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (userToken.isRevoked() || userToken.isExpired()) {
            throw new RuntimeException("Refresh token is not active");
        }
        if (jwtService.isTokenExpired(request.refreshToken())) {
            userToken.setExpired(true);
            userTokenRepository.save(userToken);
            throw new RuntimeException("Refresh token expired");
        }

        AppUser user = userToken.getUser();
        String accessToken = jwtService.generateAccessToken(user, userToken.getId());

        return new AuthResponse(accessToken, request.refreshToken());
    }

    @Transactional
    public String logout() {
        AppUser currentUser = (AppUser) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        userTokenRepository.findAllByUserIdAndRevokedFalseAndExpiredFalse(currentUser.getId())
                .stream()
                .peek(token -> token.setRevoked(true))
                .forEach(userTokenRepository::save);

        return "Logout successfully";
    }
}
