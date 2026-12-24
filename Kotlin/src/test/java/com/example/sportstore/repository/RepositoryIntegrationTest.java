package com.example.sportstore.repository;

import com.example.sportstore.entity.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class RepositoryIntegrationTest {
    @Autowired BrandRepository brands;
    @Autowired CategoryRepository categories;
    @Autowired ClothingRepository clothing;
    @Autowired UserRepository users;
    @Autowired OrderRepository orders;

    private Clothing product(String name, int price, Brand brand, Category category) {
        Clothing item = new Clothing();
        item.setModelName(name); item.setPrice(price); item.setSeason(2);
        item.setBrand(brand); item.setCategory(category);
        return clothing.saveAndFlush(item);
    }

    @Test void brandSearchAndLimit() {
        brands.saveAndFlush(new Brand("Low", 1999, 2));
        Brand high = brands.saveAndFlush(new Brand("High", 2000, 5));
        assertEquals(high.getId(), brands.findByName("High").orElseThrow().getId());
        assertEquals(List.of(high.getId()), brands.findTopRatedBrands(PageRequest.of(0, 1))
                .stream().map(Brand::getId).toList());
    }

    @Test void categoryLookup() {
        Category category = categories.saveAndFlush(new Category("Shoes"));
        assertTrue(categories.existsByCategoryName("Shoes"));
        assertEquals(category.getId(), categories.findByCategoryName("Shoes").orElseThrow().getId());
    }

    @Test void clothingSearchAndBoundedQuery() {
        Brand brand = brands.saveAndFlush(new Brand("Nike", 1964, 5));
        Category category = categories.saveAndFlush(new Category("Shoes"));
        product("Runner One", 100, brand, category);
        Clothing expensive = product("Runner Two", 200, brand, category);
        assertEquals(2, clothing.findByModelNameContainingIgnoreCase("runner").size());
        assertEquals(1, clothing.findByPriceBetween(150, 300).size());
        assertEquals(expensive.getId(), clothing.findTopRatedByBrandId(brand.getId(), PageRequest.of(0, 1)).get(0).getId());
        assertEquals(2, clothing.advancedSearch(null, "Nike", "Shoes", 50, 250, 2).size());
    }

    @Test void userEmailLookup() {
        User user = new User("test@example.com", "test-hash", "Test", "User");
        user.setCreatedAt(LocalDateTime.now());
        user = users.saveAndFlush(user);
        assertTrue(users.existsByEmail(user.getEmail()));
        assertEquals(user.getId(), users.findByEmail(user.getEmail()).orElseThrow().getId());
    }

    @Test void orderRelationsAndStatus() {
        Brand brand = brands.saveAndFlush(new Brand("Nike", 1964, 5));
        Category category = categories.saveAndFlush(new Category("Shoes"));
        Clothing first = product("First", 100, brand, category);
        Clothing second = product("Second", 200, brand, category);
        User user = new User("order@example.com", "test-hash", "Test", "User");
        user.setCreatedAt(LocalDateTime.now()); user = users.saveAndFlush(user);
        Order order = new Order(); order.setUser(user); order.setStatus(OrderStatus.ACTIVE);
        order.setOrderDate(LocalDateTime.now()); order.setOrderedClothes(List.of(first, second));
        Order saved = orders.saveAndFlush(order);
        assertEquals(2, orders.findById(saved.getId()).orElseThrow().getOrderedClothes().size());
        assertEquals(saved.getId(), orders.findByUserIdAndStatus(user.getId(), OrderStatus.ACTIVE).get(0).getId());
    }
}
