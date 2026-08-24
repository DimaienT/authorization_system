package com.authapp.service;

import com.authapp.dto.UserResponse;
import com.authapp.entity.*;
import com.authapp.exception.*;
import com.authapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final UserRepository users;
    public List<UserResponse> getAllUsers() { return users.findAll().stream().map(this::toResponse).toList(); }
    @Transactional
    public void promote(Long callerId, Long targetId) {
        if (callerId.equals(targetId)) throw new BusinessConflictException("Нельзя изменить собственную роль");
        User target = find(targetId);
        if (target.getRole() != UserRole.USER) throw new BusinessConflictException("Можно повысить только пользователя с ролью USER");
        target.setRole(UserRole.ADMIN);
    }
    @Transactional
    public void deleteUser(Long callerId, Long targetId) {
        if (callerId.equals(targetId)) throw new BusinessConflictException("Нельзя удалить себя через панель администратора");
        User target = find(targetId);
        if (target.getRole() != UserRole.USER) throw new BusinessConflictException("Администратор может удалить только пользователя с ролью USER");
        users.delete(target);
    }
    private User find(Long id) { return users.findById(id).orElseThrow(() -> new UserNotFoundException("Пользователь не найден")); }
    private UserResponse toResponse(User u) { return new UserResponse(u.getId(), u.getLogin(), u.getRole(), u.getCreatedAt(), u.getUpdatedAt()); }
}
