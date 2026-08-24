package com.authapp.service;

import com.authapp.exception.ValidationException;
import org.springframework.stereotype.Service;

@Service
public class ValidationService {
    private static final String LOGIN_PATTERN = "^[A-Za-z]{3,50}$";

    public void validateLogin(String login) {
        if (login == null || !login.matches(LOGIN_PATTERN)) {
            throw new ValidationException("Логин должен содержать от 3 до 50 латинских букв");
        }
    }

    public void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 72) {
            throw new ValidationException("Пароль должен содержать от 8 до 72 символов");
        }
        if (password.chars().anyMatch(Character::isWhitespace)) {
            throw new ValidationException("Пароль не должен содержать пробелы");
        }
        if (password.chars().noneMatch(c -> c >= 'A' && c <= 'Z')) {
            throw new ValidationException("Пароль должен содержать заглавную букву");
        }
        if (password.chars().noneMatch(c -> c >= '0' && c <= '9')) {
            throw new ValidationException("Пароль должен содержать цифру");
        }
    }
}
