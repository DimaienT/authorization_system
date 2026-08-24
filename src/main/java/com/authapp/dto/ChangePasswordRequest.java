package com.authapp.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ChangePasswordRequest {
    @NotBlank(message = "Текущий пароль обязателен")
    private String currentPassword;
    @NotBlank(message = "Новый пароль обязателен")
    private String newPassword;
    @NotBlank(message = "Подтверждение нового пароля обязательно")
    private String confirmPassword;
}
