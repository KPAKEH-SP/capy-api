package ru.ani.kapi.authservice.dto;

import lombok.Data;

@Data
public class JwtAuthenticationDto {
    private String accessToken;
    private String refreshToken;
}
