package com.authapp.controller;

import com.authapp.dto.UserResponse;
import com.authapp.security.AuthUserDetails;
import com.authapp.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService adminService;
    @GetMapping public ResponseEntity<List<UserResponse>> all() { return ResponseEntity.ok(adminService.getAllUsers()); }
    @PostMapping("/{id}/promote") public ResponseEntity<Void> promote(@PathVariable Long id, Authentication auth) {
        adminService.promote(((AuthUserDetails) auth.getPrincipal()).getId(), id); return ResponseEntity.noContent().build();
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        adminService.deleteUser(((AuthUserDetails) auth.getPrincipal()).getId(), id); return ResponseEntity.noContent().build();
    }
}
