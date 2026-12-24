package com.example.sportstore.controller;

import com.example.sportstore.dto.LoginRequest;
import com.example.sportstore.dto.UserDto;
import com.example.sportstore.entity.User;
import com.example.sportstore.mapper.EntityDtoMapper;
import com.example.sportstore.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final SecurityContextRepository contextRepository;
    private final EntityDtoMapper mapper;

    public AuthController(AuthenticationManager authenticationManager, UserRepository userRepository,
                          SecurityContextRepository contextRepository, EntityDtoMapper mapper) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.contextRepository = contextRepository;
        this.mapper = mapper;
    }

    @PostMapping("/login")
    public ResponseEntity<UserDto> login(@Valid @RequestBody LoginRequest input,
                                         HttpServletRequest request, HttpServletResponse response) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(input.getEmail(), input.getPassword()));
            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден"));
            // Spring Security 6: при ручной аутентификации явно сохраняем контекст в HTTP-сессии.
            if (request.getSession(false) != null) {
                request.changeSessionId();
            }
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            contextRepository.saveContext(context, request, response);
            return ResponseEntity.ok(mapper.toUserDto(user));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @GetMapping("/me")
    public UserDto currentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .map(mapper::toUserDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не найден"));
    }

    // POST /api/auth/logout обслуживается LogoutFilter из SecurityConfig.
}
