package com.example.sportstore.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sportstore.entity.Clothing;
import com.example.sportstore.repository.ClothingRepository;
import com.example.sportstore.service.InventoryService;

@Service
@Transactional
public class InventoryServiceImpl implements InventoryService {

    // In-memory inventory (in production, use database with inventory table)
    private final Map<Long, Integer> inventory = new ConcurrentHashMap<>();

    private final ClothingRepository clothingRepository;

    @Autowired
    public InventoryServiceImpl(ClothingRepository clothingRepository) {
        this.clothingRepository = clothingRepository;
    }


    @Override
    public boolean isInStock(Long clothingId) {
        validateClothing(clothingId);
        return inventory.getOrDefault(clothingId, 10) > 0;
    }

    @Override
    public Integer getStockQuantity(Long clothingId) {
        validateClothing(clothingId);
        return inventory.getOrDefault(clothingId, 10);
    }

    @Override
    public void updateStock(Long clothingId, Integer quantity) {
        validateClothing(clothingId);
        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }
        inventory.put(clothingId, quantity);
    }

    @Override
    public void decreaseStock(Long clothingId, Integer quantity) {
        validateClothing(clothingId);
        if (quantity == null || quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        inventory.compute(clothingId, (key, old) -> {
            int stock = old == null ? 10 : old;
            if (stock < quantity) throw new IllegalArgumentException("Insufficient stock");
            return stock - quantity;
        });
    }

    @Override
    public void increaseStock(Long clothingId, Integer quantity) {
        validateClothing(clothingId);
        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Quantity to increase cannot be negative");
        }
        inventory.compute(clothingId, (key, old) -> Math.addExact(old == null ? 10 : old, quantity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Clothing> getLowStockItems(Integer threshold) {
        return clothingRepository.findAll().stream()
                .filter(item -> inventory.getOrDefault(item.getId(), 10) <= threshold)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Clothing> getOutOfStockItems() {
        return getLowStockItems(0);
    }

    @Override
    public Map<Long, Integer> getBulkStockInfo(List<Long> clothingIds) {
        Map<Long, Integer> stockInfo = new HashMap<>();
        for (Long clothingId : clothingIds) {
            if (clothingRepository.existsById(clothingId)) {
                stockInfo.put(clothingId, inventory.getOrDefault(clothingId, 10));
            }
        }
        return stockInfo;
    }

    @Override
    public void restockItem(Long clothingId, Integer quantity) {
        validateClothing(clothingId);
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Restock quantity must be positive");
        }
        increaseStock(clothingId, quantity);
    }

    private void validateClothing(Long clothingId) {
        if (!clothingRepository.existsById(clothingId)) {
            throw new RuntimeException("Clothing not found with id: " + clothingId);
        }
    }
}
