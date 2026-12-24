package com.example.sportstore.controller;

import com.example.sportstore.dto.ClothingCreateDto;
import com.example.sportstore.dto.ClothingDto;
import com.example.sportstore.entity.Brand;
import com.example.sportstore.entity.Category;
import com.example.sportstore.entity.Clothing;
import com.example.sportstore.mapper.EntityDtoMapper;
import com.example.sportstore.service.BrandService;
import com.example.sportstore.service.CategoryService;
import com.example.sportstore.service.ClothingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.net.URI;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clothing")
public class ClothingController {

    private final ClothingService clothingService;
    private final BrandService brandService;
    private final CategoryService categoryService;
    private final EntityDtoMapper mapper;

    @Autowired
    public ClothingController(ClothingService clothingService,
                            BrandService brandService,
                            CategoryService categoryService,
                            EntityDtoMapper mapper) {
        this.clothingService = clothingService;
        this.brandService = brandService;
        this.categoryService = categoryService;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<List<ClothingDto>> getAllClothing() {
        List<ClothingDto> clothing = clothingService.findAll().stream()
                .map(mapper::toClothingDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(clothing);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClothingDto> getClothingById(@PathVariable Long id) {
        return clothingService.findById(id)
                .map(mapper::toClothingDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ClothingDto> createClothing(@Valid @RequestBody ClothingCreateDto clothingDto) {
        // Fetch brand and category
        Brand brand = brandService.findById(clothingDto.getBrandId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found with id: " + clothingDto.getBrandId()));
        Category category = categoryService.findById(clothingDto.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found with id: " + clothingDto.getCategoryId()));

        Clothing clothing = mapper.toClothing(clothingDto, brand, category);
        Clothing savedClothing = clothingService.save(clothing);
        return ResponseEntity.created(URI.create("/api/clothing/" + savedClothing.getId())).body(mapper.toClothingDto(savedClothing));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClothingDto> updateClothing(@PathVariable Long id, @Valid @RequestBody ClothingCreateDto clothingDto) {
        if (clothingService.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        Brand brand = brandService.findById(clothingDto.getBrandId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found with id: " + clothingDto.getBrandId()));
        Category category = categoryService.findById(clothingDto.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found with id: " + clothingDto.getCategoryId()));

        Clothing clothing = mapper.toClothing(clothingDto, brand, category);
        clothing.setId(id);
        Clothing updatedClothing = clothingService.update(clothing);
        return ResponseEntity.ok(mapper.toClothingDto(updatedClothing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClothing(@PathVariable Long id) {
        if (clothingService.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        clothingService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<ClothingDto>> searchClothing(@RequestParam String query) {
        List<ClothingDto> clothing = clothingService.findByModelNameContaining(query).stream()
                .map(mapper::toClothingDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(clothing);
    }

    @GetMapping("/brand/{brandId}")
    public ResponseEntity<List<ClothingDto>> getClothingByBrand(@PathVariable Long brandId) {
        Brand brand = brandService.findById(brandId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found with id: " + brandId));

        List<ClothingDto> clothing = clothingService.findByBrand(brand).stream()
                .map(mapper::toClothingDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(clothing);
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ClothingDto>> getClothingByCategory(@PathVariable Long categoryId) {
        Category category = categoryService.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found with id: " + categoryId));

        List<ClothingDto> clothing = clothingService.findByCategory(category).stream()
                .map(mapper::toClothingDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(clothing);
    }

    @GetMapping("/price-range")
    public ResponseEntity<List<ClothingDto>> getClothingByPriceRange(
            @RequestParam Integer minPrice,
            @RequestParam Integer maxPrice) {
        if (minPrice < 0 || maxPrice < minPrice) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Некорректный диапазон цен");
        List<ClothingDto> clothing = clothingService.findByPriceBetween(minPrice, maxPrice).stream()
                .map(mapper::toClothingDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(clothing);
    }
}
