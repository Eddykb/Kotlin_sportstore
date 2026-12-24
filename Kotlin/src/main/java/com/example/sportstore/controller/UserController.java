package com.example.sportstore.controller;

import com.example.sportstore.dto.UserCreateDto;
import com.example.sportstore.dto.UserDto;
import com.example.sportstore.entity.User;
import com.example.sportstore.mapper.EntityDtoMapper;
import com.example.sportstore.service.CurrentUser;
import com.example.sportstore.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final EntityDtoMapper mapper;
    private final CurrentUser currentUser;

    public UserController(UserService userService, EntityDtoMapper mapper, CurrentUser currentUser) {
        this.userService = userService;
        this.mapper = mapper;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<UserDto> getAllUsers(Authentication auth) {
        currentUser.requireAdmin(auth);
        return userService.findAll().stream().map(mapper::toUserDto).toList();
    }

    @GetMapping("/{id}")
    public UserDto getUserById(@PathVariable Long id, Authentication auth) {
        currentUser.requireOwnerOrAdmin(id, auth);
        return mapper.toUserDto(find(id));
    }

    @GetMapping("/email/{email}")
    public UserDto getUserByEmail(@PathVariable String email, Authentication auth) {
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
        currentUser.requireOwnerOrAdmin(user.getId(), auth);
        return mapper.toUserDto(user);
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> registerUser(@Valid @RequestBody UserCreateDto dto) {
        return create(dto);
    }

    @PostMapping
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserCreateDto dto, Authentication auth) {
        currentUser.requireAdmin(auth);
        return create(dto);
    }

    private ResponseEntity<UserDto> create(UserCreateDto dto) {
        User user = mapper.toUser(dto);
        user.setRole("USER");
        User saved = userService.save(user);
        return ResponseEntity.created(URI.create("/api/users/" + saved.getId())).body(mapper.toUserDto(saved));
    }

    @PutMapping("/{id}")
    public UserDto updateUser(@PathVariable Long id, @Valid @RequestBody UserCreateDto dto, Authentication auth) {
        currentUser.requireOwnerOrAdmin(id, auth);
        User user = find(id);
        // Логин — идентификатор HTTP-сессии: сохраняем его неизменным при обновлении профиля.
        if (!user.getEmail().equals(dto.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Изменение email не поддерживается");
        }
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPassword(dto.getPassword());
        return mapper.toUserDto(userService.save(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id, Authentication auth) {
        currentUser.requireAdmin(auth);
        User user = find(id);
        if (user.getEmail().equals(auth.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя удалить собственную учётную запись");
        }
        userService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private User find(Long id) {
        return userService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
    }
}
