package com.example.sportstore.service;

import com.example.sportstore.entity.*;
import com.example.sportstore.repository.*;
import com.example.sportstore.service.impl.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdditionalServicesTest {
    @Mock CategoryRepository categories;
    @Mock ClothingRepository clothing;
    @Mock UserRepository users;

    @Test void findsCategory() {
        Category category = new Category("Shoes");
        when(categories.findByCategoryName("Shoes")).thenReturn(Optional.of(category));
        assertEquals(category, new CategoryServiceImpl(categories).findByCategoryName("Shoes").orElseThrow());
    }

    @Test void searchesByTerm() {
        Clothing item = new Clothing(); item.setModelName("Running Shoes");
        when(clothing.searchByModelNameOrBrandOrCategory("%running%")).thenReturn(List.of(item));
        assertEquals(List.of(item), new SearchServiceImpl(clothing).searchClothing("Running"));
    }

    @Test void tracksStockAndRejectsNegativeQuantity() {
        when(clothing.existsById(1L)).thenReturn(true);
        InventoryService service = new InventoryServiceImpl(clothing);
        assertEquals(10, service.getStockQuantity(1L));
        service.decreaseStock(1L, 3);
        assertEquals(7, service.getStockQuantity(1L));
        assertThrows(IllegalArgumentException.class, () -> service.decreaseStock(1L, -2));
        assertThrows(IllegalArgumentException.class, () -> service.decreaseStock(1L, 8));
        service.restockItem(1L, 2);
        assertEquals(9, service.getStockQuantity(1L));
    }

    @Test void calculatesCartTotal() {
        when(users.existsById(1L)).thenReturn(true);
        when(clothing.existsById(2L)).thenReturn(true);
        Clothing item = new Clothing(); item.setId(2L); item.setPrice(100);
        when(clothing.findById(2L)).thenReturn(Optional.of(item));
        ShoppingCartService service = new ShoppingCartServiceImpl(users, clothing);
        service.addToCart(1L, 2L, 3);
        assertEquals(3, service.getCartItemsCount(1L));
        assertEquals(300.0, service.calculateCartTotal(1L), 0.001);
        assertThrows(IllegalArgumentException.class, () -> service.addToCart(1L, 2L, -1));
        service.clearCart(1L);
        assertEquals(0, service.getCartItemsCount(1L));
    }
}
