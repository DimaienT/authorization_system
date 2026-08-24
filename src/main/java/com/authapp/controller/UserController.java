package com.authapp.controller;

import com.authapp.dto.*;
import com.authapp.entity.User;
import com.authapp.security.AuthUserDetails;
import com.authapp.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class UserController {
    private final AuthService authService;
    @GetMapping public ResponseEntity<UserResponse> me(Authentication auth) {
        User user = authService.getUserById(((AuthUserDetails) auth.getPrincipal()).getId());
        return ResponseEntity.ok(new UserResponse(user.getId(), user.getLogin(), user.getRole(), user.getCreatedAt(), user.getUpdatedAt()));
    }
    @PatchMapping("/password") public ResponseEntity<Void> password(@Valid @RequestBody ChangePasswordRequest request, Authentication auth) {
        authService.changePassword(((AuthUserDetails) auth.getPrincipal()).getId(), request); return ResponseEntity.noContent().build();
    }
    @DeleteMapping public ResponseEntity<Void> delete(@Valid @RequestBody DeleteAccountRequest request, Authentication auth) {
        authService.deleteOwnAccount(((AuthUserDetails) auth.getPrincipal()).getId(), request); return ResponseEntity.noContent().build();
    }
}
