package com.example.sportstore.dto;

import jakarta.validation.constraints.*;

public class CategoryCreateDto {
    @NotBlank @Size(max = 255)
    private String categoryName;

    // Getters and Setters
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
}
