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
import com.example.sportstore.repository.BrandRepository;
import com.example.sportstore.service.impl.BrandServiceImpl;

@ExtendWith(MockitoExtension.class)
class BrandServiceTest {

    @Mock
    private BrandRepository brandRepository;

    @InjectMocks
    private BrandServiceImpl brandService;

    @Test
    void testFindBrandByName() {
        // 1. ПОДГОТОВКА
        Brand puma = new Brand();
        puma.setId(3L);
        puma.setName("Puma");
        puma.setSince(1948);
        puma.setRating(4);

        // 2. НАСТРОЙКА
        when(brandRepository.findByName("Puma"))
                .thenReturn(java.util.Optional.of(puma));

        // 3. ВЫПОЛНЕНИЕ
        java.util.Optional<Brand> foundBrand = brandService.findByName("Puma");

        // 4. ПРОВЕРКА
        assertTrue(foundBrand.isPresent());
        Brand actualBrand = foundBrand.get();
        assertEquals("Puma", actualBrand.getName());
        assertEquals(1948, actualBrand.getSince());
        assertEquals(4, actualBrand.getRating());
        verify(brandRepository, times(1)).findByName("Puma");

    }

    @Test
    void testFindBrandsByRating() {
        // 1. ПОДГОТОВКА
        Brand nike = new Brand();
        nike.setId(1L);
        nike.setName("Nike");
        nike.setRating(5);

        Brand adidas = new Brand();
        adidas.setId(2L);
        adidas.setName("Adidas");
        adidas.setRating(4);

        // 2. НАСТРОЙКА
        when(brandRepository.findByRatingGreaterThanEqual(4))
                .thenReturn(Arrays.asList(nike, adidas));

        // 3. ВЫПОЛНЕНИЕ
        List<Brand> highRatedBrands = brandService.findByRatingGreaterThanEqual(4);

        // 4. ПРОВЕРКА
        assertEquals(2, highRatedBrands.size());
        assertEquals("Nike", highRatedBrands.get(0).getName());
        assertEquals("Adidas", highRatedBrands.get(1).getName());
        verify(brandRepository, times(1)).findByRatingGreaterThanEqual(4);

    }
}
