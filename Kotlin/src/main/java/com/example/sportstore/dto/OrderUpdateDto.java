package com.example.sportstore.dto;

import jakarta.validation.constraints.*;

import com.example.sportstore.entity.OrderStatus;

public class OrderUpdateDto {

    @NotNull
    private OrderStatus status;

    // Getters and Setters
    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
