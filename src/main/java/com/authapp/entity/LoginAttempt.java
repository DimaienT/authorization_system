package com.authapp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "login_attempts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class LoginAttempt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "ip_address", nullable = false, unique = true, length = 45)
    private String ipAddress;
    @Column(name = "failed_attempts", nullable = false)
    private Integer failedAttempts;
    @Column(name = "first_failed_at")
    private LocalDateTime firstFailedAt;
    @Column(name = "last_failed_at")
    private LocalDateTime lastFailedAt;
    @Column(name = "blocked_until")
    private LocalDateTime blockedUntil;
}
