package com.authapp.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class DeleteAccountRequest {
    @NotBlank(message = "Текущий пароль обязателен")
    private String currentPassword;
}
