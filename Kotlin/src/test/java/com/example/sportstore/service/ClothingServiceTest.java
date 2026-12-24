package com.example.sportstore.service;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.sportstore.entity.Brand;
import com.example.sportstore.entity.Category;
import com.example.sportstore.entity.Clothing;
import com.example.sportstore.repository.ClothingRepository;
import com.example.sportstore.service.impl.ClothingServiceImpl;

@ExtendWith(MockitoExtension.class)
class ClothingServiceTest {

    @Mock
    private ClothingRepository clothingRepository;

    @InjectMocks
    private ClothingServiceImpl clothingService;

    @Test
    void testFindClothingById() {
        // 1. ПОДГОТОВКА
        Brand adidas = new Brand();
        adidas.setId(2L);
        adidas.setName("Adidas");
        
        Category jacket = new Category();
        jacket.setId(2L);
        jacket.setCategoryName("Jackets");
        
        Clothing testClothing = new Clothing();
        testClothing.setId(5L);
        testClothing.setModelName("Adicolor Jacket");
        testClothing.setPrice(80);
        testClothing.setBrand(adidas);
        testClothing.setCategory(jacket);
        
        // 2. НАСТРОЙКА
        when(clothingRepository.findById(5L)).thenReturn(java.util.Optional.of(testClothing));
        
        // 3. ВЫПОЛНЕНИЕ
        java.util.Optional<Clothing> foundClothing = clothingService.findById(5L);
        
        // 4. ПРОВЕРКА
        assertTrue(foundClothing.isPresent());
        Clothing actualClothing = foundClothing.get();
        assertEquals("Adicolor Jacket", actualClothing.getModelName());
        assertEquals(80, actualClothing.getPrice());
        assertEquals("Adidas", actualClothing.getBrand().getName());
        verify(clothingRepository, times(1)).findById(5L);
        
    }

    @Test
    void testSaveNewClothing() {
        // 1. ПОДГОТОВКА
        Brand puma = new Brand();
        puma.setId(3L);
        puma.setName("Puma");
        
        Category shorts = new Category();
        shorts.setId(3L);
        shorts.setCategoryName("Shorts");
        
        Clothing newClothing = new Clothing();
        newClothing.setModelName("Essentials Shorts");
        newClothing.setPrice(40);
        newClothing.setSeason(2);
        newClothing.setBrand(puma);
        newClothing.setCategory(shorts);
        
        Clothing savedClothing = new Clothing();
        savedClothing.setId(10L);
        savedClothing.setModelName("Essentials Shorts");
        savedClothing.setPrice(40);
        savedClothing.setSeason(2);
        savedClothing.setBrand(puma);
        savedClothing.setCategory(shorts);
        
        // 2. НАСТРОЙКА
        when(clothingRepository.save(newClothing)).thenReturn(savedClothing);
        
        // 3. ВЫПОЛНЕНИЕ
        Clothing result = clothingService.save(newClothing);
        
        // 4. ПРОВЕРКА
        assertEquals(10L, result.getId());
        assertEquals("Essentials Shorts", result.getModelName());
        assertEquals(40, result.getPrice());
        assertEquals("Puma", result.getBrand().getName());
        verify(clothingRepository, times(1)).save(newClothing);
        
    }
}
