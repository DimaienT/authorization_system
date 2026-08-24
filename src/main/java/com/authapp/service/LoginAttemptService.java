package com.authapp.service;

import com.authapp.entity.LoginAttempt;
import com.authapp.exception.IpBlockedException;
import com.authapp.repository.LoginAttemptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LoginAttemptService {
    private final LoginAttemptRepository repository;
    @Value("${app.login.max-attempts}") private int maxAttempts;
    @Value("${app.login.block-duration-minutes}") private int blockMinutes;
    @Value("${app.login.attempt-window-minutes}") private int windowMinutes;

    @Transactional
    public void checkLoginAttempts(String ip) {
        repository.findByIpAddress(ip).ifPresent(attempt -> {
            if (attempt.getBlockedUntil() != null && attempt.getBlockedUntil().isAfter(LocalDateTime.now())) {
                throw new IpBlockedException("Слишком много неудачных попыток входа. Попробуйте позже");
            }
        });
    }
    @Transactional
    public void recordFailedAttempt(String ip) {
        LocalDateTime now = LocalDateTime.now();
        LoginAttempt a = repository.findByIpAddress(ip).orElseGet(LoginAttempt::new);
        if (a.getId() == null || a.getFirstFailedAt() == null || a.getFirstFailedAt().isBefore(now.minusMinutes(windowMinutes))) {
            a.setIpAddress(ip); a.setFailedAttempts(0); a.setFirstFailedAt(now); a.setBlockedUntil(null);
        }
        a.setFailedAttempts(a.getFailedAttempts() + 1);
        a.setLastFailedAt(now);
        if (a.getFailedAttempts() >= maxAttempts) a.setBlockedUntil(now.plusMinutes(blockMinutes));
        repository.save(a);
    }
    @Transactional public void resetLoginAttempts(String ip) { repository.findByIpAddress(ip).ifPresent(repository::delete); }
    @Scheduled(fixedRateString = "${app.login.cleanup-interval-minutes:60}", timeUnit = java.util.concurrent.TimeUnit.MINUTES)
    @Transactional public void cleanup() { repository.deleteByLastFailedAtBefore(LocalDateTime.now().minusDays(1)); }
}
