package com.example.sportstore.service;

import com.example.sportstore.entity.*;
import com.example.sportstore.repository.*;
import com.example.sportstore.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock OrderRepository orders;
    @Mock UserRepository users;
    @Mock ClothingRepository clothes;
    @InjectMocks OrderServiceImpl service;

    @Test void createsOrderWithUserItemsDateAndActiveStatus() {
        User user = new User(); user.setId(1L);
        Clothing item = new Clothing(); item.setId(2L); item.setPrice(150);
        when(users.findById(1L)).thenReturn(Optional.of(user));
        when(clothes.findAllById(List.of(2L))).thenReturn(List.of(item));
        when(orders.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Order result = service.createOrder(1L, List.of(2L));
        assertEquals(user, result.getUser());
        assertEquals(List.of(item), result.getOrderedClothes());
        assertEquals(OrderStatus.ACTIVE, result.getStatus());
        assertNotNull(result.getOrderDate());
        verify(orders).save(result);
    }

    @Test void rejectsMissingItem() {
        User user = new User(); user.setId(1L);
        when(users.findById(1L)).thenReturn(Optional.of(user));
        when(clothes.findAllById(List.of(2L))).thenReturn(List.of());
        assertThrows(ResponseStatusException.class, () -> service.createOrder(1L, List.of(2L)));
        verifyNoInteractions(orders);
    }

    @Test void rejectsEmptyOrDuplicateItems() {
        assertThrows(ResponseStatusException.class, () -> service.createOrder(1L, List.of()));
        assertThrows(ResponseStatusException.class, () -> service.createOrder(1L, List.of(2L, 2L)));
        verifyNoInteractions(orders, users, clothes);
    }

    @Test void calculatesTotal() {
        Clothing first = new Clothing(); first.setPrice(150);
        Clothing second = new Clothing(); second.setPrice(80);
        Order order = new Order(); order.setOrderedClothes(List.of(first, second));
        when(orders.findById(1L)).thenReturn(Optional.of(order));
        assertEquals(230.0, service.calculateOrderTotal(1L), 0.0001);
    }
}
