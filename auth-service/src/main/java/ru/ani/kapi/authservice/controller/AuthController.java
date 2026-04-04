package ru.ani.kapi.authservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.ani.kapi.authservice.dto.*;
import ru.ani.kapi.authservice.service.AuthService;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> authMe(Authentication authentication) {
        return ResponseEntity.ok(authService.authMe(authentication));
    }

    @PostMapping("/sign-in")
    public ResponseEntity<AccessTokenResponseDto> signIn(@RequestBody UserCredentialDto dto) {
        return buildAuthResponse(authService.signIn(dto));
    }

    @PostMapping("/register")
    public ResponseEntity<AccessTokenResponseDto> register(@Valid @RequestBody UserDto dto) {
        return buildAuthResponse(authService.addUser(dto));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AccessTokenResponseDto> refresh(
            @CookieValue(value = "refresh_token", required = false) String refreshToken) {
        if (refreshToken == null) {
            throw new BadCredentialsException("Refresh token is missing");
        }
        return ResponseEntity.ok(authService.refreshToken(refreshToken));
    }

    private ResponseCookie createRefreshCookie(String refreshToken) {
        return ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(60 * 60 * 24 * 7)
                .sameSite("Lax")
                .build();
    }

    private ResponseEntity<AccessTokenResponseDto> buildAuthResponse(AuthTokens tokens) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, createRefreshCookie(tokens.refreshToken()).toString())
                .body(new AccessTokenResponseDto(tokens.accessToken()));
    }
}
