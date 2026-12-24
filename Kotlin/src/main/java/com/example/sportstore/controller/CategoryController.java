package com.example.sportstore.controller;

import com.example.sportstore.dto.CategoryCreateDto;
import com.example.sportstore.dto.CategoryDto;
import com.example.sportstore.entity.Category;
import com.example.sportstore.mapper.EntityDtoMapper;
import com.example.sportstore.service.CategoryService;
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
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final EntityDtoMapper mapper;

    @Autowired
    public CategoryController(CategoryService categoryService, EntityDtoMapper mapper) {
        this.categoryService = categoryService;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        List<CategoryDto> categories = categoryService.findAll().stream()
                .map(mapper::toCategoryDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryDto> getCategoryById(@PathVariable Long id) {
        return categoryService.findById(id)
                .map(mapper::toCategoryDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CategoryDto> createCategory(@Valid @RequestBody CategoryCreateDto categoryDto) {
        Category category = mapper.toCategory(categoryDto);
        Category savedCategory = categoryService.save(category);
        return ResponseEntity.created(URI.create("/api/categories/" + savedCategory.getId())).body(mapper.toCategoryDto(savedCategory));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryDto> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryCreateDto categoryDto) {
        if (categoryService.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        Category category = mapper.toCategory(categoryDto);
        category.setId(id);
        Category updatedCategory = categoryService.update(category);
        return ResponseEntity.ok(mapper.toCategoryDto(updatedCategory));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        if (categoryService.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        categoryService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<CategoryDto> getCategoryByName(@RequestParam String name) {
        return categoryService.findByCategoryName(name)
                .map(mapper::toCategoryDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
