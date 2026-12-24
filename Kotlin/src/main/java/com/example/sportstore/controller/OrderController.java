package com.example.sportstore.controller;

import com.example.sportstore.dto.OrderCreateDto;
import com.example.sportstore.dto.OrderDto;
import com.example.sportstore.dto.OrderUpdateDto;
import com.example.sportstore.entity.Order;
import com.example.sportstore.entity.OrderStatus;
import com.example.sportstore.mapper.EntityDtoMapper;
import com.example.sportstore.service.CurrentUser;
import com.example.sportstore.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;
    private final EntityDtoMapper mapper;
    private final CurrentUser currentUser;

    public OrderController(OrderService orders, EntityDtoMapper mapper, CurrentUser currentUser) {
        this.orders = orders;
        this.mapper = mapper;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<OrderDto> getAllOrders(Authentication auth) {
        List<Order> result = currentUser.isAdmin(auth) ? orders.findAll() : orders.findByUserId(currentUser.get(auth).getId());
        return result.stream().map(mapper::toOrderDto).toList();
    }

    @GetMapping("/{id}")
    public OrderDto getOrderById(@PathVariable Long id, Authentication auth) {
        return mapper.toOrderDto(accessible(id, auth));
    }

    @PostMapping
    public ResponseEntity<OrderDto> createOrder(@Valid @RequestBody OrderCreateDto dto, Authentication auth) {
        currentUser.requireOwnerOrAdmin(dto.getUserId(), auth);
        if (dto.getStatus() != null && dto.getStatus() != OrderStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Новый заказ должен иметь статус ACTIVE");
        }
        Order saved = orders.createOrder(dto.getUserId(), dto.getClothingIds());
        return ResponseEntity.created(URI.create("/api/orders/" + saved.getId())).body(mapper.toOrderDto(saved));
    }

    @PutMapping("/{id}/status")
    public OrderDto updateOrderStatus(@PathVariable Long id, @Valid @RequestBody OrderUpdateDto dto,
                                      Authentication auth) {
        currentUser.requireAdmin(auth);
        return mapper.toOrderDto(orders.updateOrderStatus(id, dto.getStatus()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id, Authentication auth) {
        Order order = accessible(id, auth);
        if (!currentUser.isAdmin(auth) && order.getStatus() != OrderStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Удалить можно только активный заказ");
        }
        orders.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    public List<OrderDto> getOrdersByUser(@PathVariable Long userId, Authentication auth) {
        currentUser.requireOwnerOrAdmin(userId, auth);
        return orders.findByUserId(userId).stream().map(mapper::toOrderDto).toList();
    }

    @GetMapping("/status/{status}")
    public List<OrderDto> getOrdersByStatus(@PathVariable OrderStatus status, Authentication auth) {
        List<Order> result = currentUser.isAdmin(auth) ? orders.findByStatus(status)
                : orders.findByUserAndStatus(currentUser.get(auth), status);
        return result.stream().map(mapper::toOrderDto).toList();
    }

    @GetMapping("/{id}/total")
    public Double getOrderTotal(@PathVariable Long id, Authentication auth) {
        accessible(id, auth);
        return orders.calculateOrderTotal(id);
    }

    private Order accessible(Long id, Authentication auth) {
        Order order = orders.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден"));
        currentUser.requireOwnerOrAdmin(order.getUser().getId(), auth);
        return order;
    }
}
