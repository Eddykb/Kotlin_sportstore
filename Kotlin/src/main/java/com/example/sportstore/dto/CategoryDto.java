package com.example.sportstore.dto;


public class CategoryDto extends BaseDto {
    private String categoryName;

    // Constructors
    public CategoryDto() {}

    public CategoryDto(String categoryName) {
        this.categoryName = categoryName;
    }

    // Getters and Setters
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
}
