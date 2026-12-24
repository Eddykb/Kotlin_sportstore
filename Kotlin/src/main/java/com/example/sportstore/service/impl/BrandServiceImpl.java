package com.example.sportstore.service.impl;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.PageRequest;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sportstore.entity.Brand;
import com.example.sportstore.repository.BrandRepository;
import com.example.sportstore.service.BrandService;

@Service
@Transactional
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;

    @Autowired
    public BrandServiceImpl(BrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Brand> findAll() {
        return brandRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Brand> findById(Long id) {
        return brandRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Brand> findByName(String name) {
        return brandRepository.findByName(name);
    }

    @Override
    public Brand save(Brand brand) {
        return brandRepository.save(brand);
    }

    @Override
    public Brand update(Brand brand) {
        Brand existing = brandRepository.findById(brand.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Запись не найдена"));
        existing.setName(brand.getName());
        existing.setSince(brand.getSince());
        existing.setRating(brand.getRating());
        return brandRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        brandRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Brand> findByRatingGreaterThanEqual(Integer minRating) {
        return brandRepository.findByRatingGreaterThanEqual(minRating);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Brand> findBrandsEstablishedAfter(Integer year) {
        return brandRepository.findBySinceGreaterThanEqual(year);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Brand> findTopRatedBrands(int limit) {
        return brandRepository.findTopRatedBrands(PageRequest.of(0, limit));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        return brandRepository.existsByName(name);
    }
}
