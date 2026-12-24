package com.example.sportstore.dto;

import jakarta.validation.constraints.*;

// For creating new brands (without ID)
public class BrandCreateDto {
    @NotBlank @Size(max = 255)
    private String name;
    @NotNull @Min(1800) @Max(2100)
    private Integer since;
    @NotNull @Min(1) @Max(5)
    private Integer rating;

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getSince() { return since; }
    public void setSince(Integer since) { this.since = since; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
}
