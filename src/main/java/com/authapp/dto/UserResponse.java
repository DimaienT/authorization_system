package com.authapp.dto;

import com.authapp.entity.UserRole;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class UserResponse {
    private Long id;
    private String login;
    private UserRole role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
