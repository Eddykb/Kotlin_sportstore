package com.example.sportstore.repository;

import java.util.List;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.sportstore.entity.Brand;

@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {

    // Поиск по Name
    List<Brand> findByNameContainingIgnoreCase(String name);

    // Поиск brands с clothings
    @Query("SELECT DISTINCT a FROM Brand a JOIN a.clothes b")
    List<Brand> findBrandsWithClothes();

    // Подсчет количества clothes brenda
    @Query("SELECT COUNT(b) FROM Clothing b WHERE b.brand.id = :brandId")
    Long countClothesByBrandId(@Param("brandId") Long brandId);

    public List<Brand> findByRatingGreaterThanEqual(Integer minRating);

    public List<Brand> findBySinceGreaterThanEqual(Integer year);

    @Query("SELECT a FROM Brand a ORDER BY a.rating DESC, a.id ASC")
    List<Brand> findTopRatedBrands(Pageable pageable);

    public boolean existsByName(String name);

    public Optional<Brand> findByName(String name);


}
