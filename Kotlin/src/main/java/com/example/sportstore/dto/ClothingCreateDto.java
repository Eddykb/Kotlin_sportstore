package com.example.sportstore.dto;

import jakarta.validation.constraints.*;

public class ClothingCreateDto {

    @NotBlank @Size(max = 255)
    private String modelName;
    @NotNull @Min(1) @Max(4)
    private Integer season;
    @NotNull @Positive
    private Integer price;
    @NotNull @Positive
    private Long brandId;
    @NotNull @Positive
    private Long categoryId;

    // Getters and Setters
    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public Integer getSeason() {
        return season;
    }

    public void setSeason(Integer season) {
        this.season = season;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public Long getBrandId() {
        return brandId;
    }

    public void setBrandId(Long brandId) {
        this.brandId = brandId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
