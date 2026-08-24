package com.authapp.repository;

import com.authapp.entity.User;
import com.authapp.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByLogin(String login);
    boolean existsByLogin(String login);
    long countByRole(UserRole role);
}
