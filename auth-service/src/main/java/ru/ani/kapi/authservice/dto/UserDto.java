package ru.ani.kapi.authservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;

public record UserDto(
        @NotNull(message = "Тэг не может быть пустым")
        @Length(min = 3, max = 12, message = "Тэг должен быть от 3 до 12 символов в длину")
        String userTag,

        @NotNull(message = "Почта не может быть пустой")
        @Email(message = "Указан неизвестный формат почты")
        String email,

        @NotNull(message = "Пароль не может быть пустым")
        @Length(min = 6, message = "Пароль должен быть не короче 6 символов")
        String password
) {}