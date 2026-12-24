package com.example.sportstore.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.HashSet;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sportstore.entity.Clothing;
import com.example.sportstore.entity.Order;
import com.example.sportstore.entity.OrderStatus;
import com.example.sportstore.entity.User;
import com.example.sportstore.repository.ClothingRepository;
import com.example.sportstore.repository.OrderRepository;
import com.example.sportstore.repository.UserRepository;
import com.example.sportstore.service.OrderService;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ClothingRepository clothingRepository;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository,
            UserRepository userRepository,
            ClothingRepository clothingRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.clothingRepository = clothingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    @Override
    public Order save(Order order) {
        order.setOrderDate(LocalDateTime.now());
        if (order.getStatus() == null) {
            order.setStatus(OrderStatus.ACTIVE);
        }
        return orderRepository.save(order);
    }

    @Override
    public Order update(Order order) {
        if (!orderRepository.existsById(order.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден");
        }
        return orderRepository.save(order);
    }

    @Override
    public void deleteById(Long id) {
        orderRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByUser(User user) {
        return orderRepository.findByUser(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }



    @Override
    @Transactional(readOnly = true)
    public List<Order> findRecentOrders(int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        return orderRepository.findByOrderDateAfter(startDate);
    }

    @Override
    public Order createOrder(Long userId, List<Long> clothingIds) {
        if (clothingIds == null || clothingIds.isEmpty()
                || new HashSet<>(clothingIds).size() != clothingIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите непустой список уникальных ID товаров");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
        List<Clothing> items = clothingRepository.findAllById(clothingIds);
        if (items.size() != clothingIds.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Один или несколько товаров не найдены");
        }
        Order order = new Order();
        order.setUser(user);
        order.setOrderedClothes(items);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.ACTIVE);
        return orderRepository.save(order);
    }

    @Override
    public Order updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден"));

        order.setStatus(status);
        return orderRepository.save(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByUserAndStatus(User user, OrderStatus status) {
        return orderRepository.findByUserAndStatus(user, status);
    }



    @Override
    @Transactional(readOnly = true)
    public Double calculateOrderTotal(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден"));

        return order.getOrderedClothes().stream()
                .mapToDouble(clothing -> clothing.getPrice() != null ? clothing.getPrice().doubleValue() : 0.0)
                .sum();
    }


}
