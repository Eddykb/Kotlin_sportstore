package com.example.sportstore.dto;

import jakarta.validation.constraints.*;

import java.util.List;

import com.example.sportstore.entity.OrderStatus;

public class OrderCreateDto {

    @NotNull @Positive
    private Long userId;
    @NotEmpty @Size(max = 100)
    private List<@NotNull @Positive Long> clothingIds;
    private OrderStatus status;

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<Long> getClothingIds() {
        return clothingIds;
    }

    public void setClothingIds(List<Long> clothingIds) {
        this.clothingIds = clothingIds;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
