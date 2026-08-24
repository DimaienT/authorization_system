package com.authapp.security;

import com.authapp.entity.User;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.*;

@Getter @AllArgsConstructor
public class AuthUserDetails implements UserDetails {
    private final Long id;
    private final String login;
    private final String password;
    private final Collection<? extends GrantedAuthority> authorities;

    public static AuthUserDetails build(User user) {
        return new AuthUserDetails(user.getId(), user.getLogin(), user.getPasswordHash(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
    }
    @Override public String getUsername() { return login; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
