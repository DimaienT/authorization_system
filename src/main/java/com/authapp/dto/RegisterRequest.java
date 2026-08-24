package com.authapp.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RegisterRequest {
    @NotBlank(message = "Логин обязателен")
    private String login;
    @NotBlank(message = "Пароль обязателен")
    private String password;
    @NotBlank(message = "Подтверждение пароля обязательно")
    private String confirmPassword;
}
