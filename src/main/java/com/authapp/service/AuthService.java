package com.authapp.service;

import com.authapp.dto.*;
import com.authapp.entity.*;
import com.authapp.exception.*;
import com.authapp.repository.UserRepository;
import com.authapp.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwt;
    private final LoginAttemptService attempts;
    private final ValidationService validation;

    @Transactional
    public void register(RegisterRequest request) {
        validation.validateLogin(request.getLogin());
        validation.validatePassword(request.getPassword());
        if (!request.getPassword().equals(request.getConfirmPassword())) throw new ValidationException("Пароли не совпадают");
        if (users.existsByLogin(request.getLogin())) throw new UserAlreadyExistsException("Логин уже занят");
        User user = new User();
        user.setLogin(request.getLogin()); user.setPasswordHash(encoder.encode(request.getPassword())); user.setRole(UserRole.USER);
        users.save(user);
    }
    @Transactional
    public LoginResult login(LoginRequest request, String ip) {
        attempts.checkLoginAttempts(ip);
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getLogin(), request.getPassword()));
            User user = users.findByLogin(request.getLogin()).orElseThrow();
            attempts.resetLoginAttempts(ip);
            return new LoginResult(jwt.generateAccessToken(user), jwt.generateRefreshToken(user));
        } catch (Exception e) {
            attempts.recordFailedAttempt(ip);
            throw new AuthenticationException("Неверный логин или пароль");
        }
    }
    public AuthResponse refresh(String refreshToken) {
        Long userId = jwt.getUserIdFromRefreshToken(refreshToken);
        User user = users.findById(userId).orElseThrow(() -> new AuthenticationException("Пользователь не найден"));
        return new AuthResponse(jwt.generateAccessToken(user), "Bearer");
    }
    @Transactional
    public void changePassword(Long id, ChangePasswordRequest request) {
        User user = getUserById(id);
        if (!encoder.matches(request.getCurrentPassword(), user.getPasswordHash())) throw new ValidationException("Текущий пароль указан неверно");
        validation.validatePassword(request.getNewPassword());
        if (!request.getNewPassword().equals(request.getConfirmPassword())) throw new ValidationException("Пароли не совпадают");
        user.setPasswordHash(encoder.encode(request.getNewPassword()));
    }
    @Transactional
    public void deleteOwnAccount(Long id, DeleteAccountRequest request) {
        User user = getUserById(id);
        if (!encoder.matches(request.getCurrentPassword(), user.getPasswordHash())) throw new ValidationException("Текущий пароль указан неверно");
        if (user.getRole() == UserRole.ADMIN && users.countByRole(UserRole.ADMIN) <= 1) {
            throw new BusinessConflictException("Нельзя удалить последнего администратора");
        }
        users.delete(user);
    }
    public User getUserById(Long id) { return users.findById(id).orElseThrow(() -> new UserNotFoundException("Пользователь не найден")); }
}
