package com.example.sportstore.dto;

import jakarta.validation.constraints.*;

public class LoginRequest {

    @NotBlank(message = "Email обязателен")
    @Email @Size(max = 255)
    private String email;

    @NotBlank(message = "Пароль обязателен")
    @Size(max = 72)
    private String password;

    // Конструкторы
    public LoginRequest() {}

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    // Геттеры и сеттеры
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
