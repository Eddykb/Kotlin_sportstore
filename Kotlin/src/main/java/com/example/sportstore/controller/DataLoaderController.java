package com.example.sportstore.controller;

import com.example.sportstore.entity.*;
import com.example.sportstore.repository.ClothingRepository;
import com.example.sportstore.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test-data")
public class DataLoaderController {
    private final BrandService brands;
    private final CategoryService categories;
    private final ClothingService clothes;
    private final ClothingRepository clothingRepository;
    private final UserService users;

    public DataLoaderController(BrandService brands, CategoryService categories,
                                ClothingService clothes, ClothingRepository clothingRepository,
                                UserService users) {
        this.brands = brands;
        this.categories = categories;
        this.clothes = clothes;
        this.clothingRepository = clothingRepository;
        this.users = users;
    }

    @PostMapping("/load-all")
    @Transactional
    public ResponseEntity<String> loadAllTestData() {
        Brand nike = brands.findByName("Nike").orElseGet(() -> brands.save(new Brand("Nike", 1964, 5)));
        Brand adidas = brands.findByName("Adidas").orElseGet(() -> brands.save(new Brand("Adidas", 1949, 5)));
        brands.findByName("Puma").orElseGet(() -> brands.save(new Brand("Puma", 1948, 4)));
        Category shoes = categories.findByCategoryName("Running Shoes")
                .orElseGet(() -> categories.save(new Category("Running Shoes")));
        Category basketball = categories.findByCategoryName("Basketball Apparel")
                .orElseGet(() -> categories.save(new Category("Basketball Apparel")));
        categories.findByCategoryName("Football Jerseys")
                .orElseGet(() -> categories.save(new Category("Football Jerseys")));

        addClothing("Air Max 270", 150, nike, shoes);
        addClothing("Ultraboost 22", 180, adidas, shoes);
        addClothing("Basketball Jersey", 80, nike, basketball);
        if (users.findByEmail("user@sportstore.example").isEmpty()) {
            users.save(new User("user@sportstore.example", "DemoUser123", "Test", "User"));
        }
        return ResponseEntity.ok("Test data loaded successfully!");
    }

    private void addClothing(String name, int price, Brand brand, Category category) {
        if (clothingRepository.findFirstByModelNameIgnoreCase(name).isEmpty()) {
            Clothing item = new Clothing();
            item.setModelName(name);
            item.setSeason(2);
            item.setPrice(price);
            item.setBrand(brand);
            item.setCategory(category);
            clothes.save(item);
        }
    }
}
