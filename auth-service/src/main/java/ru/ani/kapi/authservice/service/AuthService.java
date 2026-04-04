package ru.ani.kapi.authservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ani.kapi.authservice.client.ProfileServiceClient;
import ru.ani.kapi.authservice.dto.*;
import ru.ani.kapi.authservice.entity.User;
import ru.ani.kapi.authservice.repository.UserRepository;
import ru.ani.kapi.authservice.security.jwt.JwtService;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final ProfileServiceClient profileServiceClient;

    public UserResponseDto authMe(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        return new UserResponseDto(userId);
    }

    public AuthTokens signIn(UserCredentialDto dto) {
        User user = findByCredentials(dto);
        return toTokenResponse(user);
    }

    public AccessTokenResponseDto refreshToken(String refreshToken) {
        jwtService.validateToken(refreshToken);
        User user = findById(jwtService.getUserId(refreshToken));
        return new AccessTokenResponseDto(
                jwtService.generateAccessToken(user.getUserId())
        );
    }

    @Transactional
    public AuthTokens addUser(UserDto userDto) {
        User user = new User();
        user.setEmail(userDto.email());
        user.setPassword(passwordEncoder.encode(userDto.password()));
        user.setCreatedAt(Instant.now());
        user = userRepository.save(user);

        profileServiceClient.createProfile(user.getUserId(), userDto.userTag());

        return toTokenResponse(user);
    }

    private AuthTokens toTokenResponse(User user) {
        return new AuthTokens(
                jwtService.generateAccessToken(user.getUserId()),
                jwtService.generateRefreshToken(user.getUserId())
        );
    }

    private User findByCredentials(UserCredentialDto dto) {
        return userRepository.findByEmail(dto.email())
                .filter(user -> passwordEncoder.matches(dto.password(), user.getPassword()))
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
    }

    private User findById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
    }
}
