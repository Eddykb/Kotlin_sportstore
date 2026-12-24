package com.example.sportstore.service;

import com.example.sportstore.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CurrentUser {
    private final UserService users;

    public CurrentUser(UserService users) { this.users = users; }

    public User get(Authentication auth) {
        return users.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден"));
    }

    public boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    public void requireAdmin(Authentication auth) {
        if (!isAdmin(auth)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Требуются права администратора");
    }

    public void requireOwnerOrAdmin(Long userId, Authentication auth) {
        if (!isAdmin(auth) && !get(auth).getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Доступ к чужим данным запрещён");
        }
    }
}
