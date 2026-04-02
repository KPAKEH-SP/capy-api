package ru.ani.kapi.authservice.dto;

import lombok.Data;

@Data
public class UserCredentialDto {
    private String userTag;
    private String password;
}
