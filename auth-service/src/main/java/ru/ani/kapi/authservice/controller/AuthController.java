package ru.ani.kapi.authservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;
import ru.ani.kapi.authservice.dto.AccessTokenResponseDto;
import ru.ani.kapi.authservice.dto.JwtAuthenticationDto;
import ru.ani.kapi.authservice.dto.UserCredentialDto;
import ru.ani.kapi.authservice.dto.UserDto;
import ru.ani.kapi.authservice.service.AuthService;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    @GetMapping("/me")
    public ResponseEntity<?> authMe(Authentication authentication) {
        return ResponseEntity.ok(authService.authMe(authentication));
    }

    @PostMapping("/sign-in")
    public ResponseEntity<?> signIn(@RequestBody UserCredentialDto dto) throws AuthenticationException {
        JwtAuthenticationDto jwt = authService.signIn(dto);

        AccessTokenResponseDto response = AccessTokenResponseDto.builder()
                .accessToken(jwt.getAccessToken())
                .build();
        ResponseCookie cookie = createRefreshCookie(jwt.getRefreshToken());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody UserDto userDto) {
        JwtAuthenticationDto jwt = authService.addUser(userDto);

        AccessTokenResponseDto accessToken = AccessTokenResponseDto.builder()
                .accessToken(jwt.getAccessToken())
                .build();
        ResponseCookie cookie = createRefreshCookie(jwt.getRefreshToken());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(accessToken);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@CookieValue(value = "refresh_token", required = false) String refreshToken) throws Exception {
        if (refreshToken == null) {
            throw new BadCredentialsException("Refresh token is missing");
        }

        AccessTokenResponseDto response = AccessTokenResponseDto.builder()
                .accessToken(authService.refreshToken(refreshToken).getAccessToken())
                .build();

        return ResponseEntity.ok(response);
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
}
