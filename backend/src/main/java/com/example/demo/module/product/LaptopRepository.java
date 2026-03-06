package com.example.demo.module.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface LaptopRepository extends JpaRepository<Laptop, Long> {

    Optional<Laptop> findBySlug(String slug);

    // Tìm kiếm + lọc có phân trang
    @Query("""
        SELECT l FROM Laptop l
        WHERE l.isActive = true
          AND (:brandId IS NULL OR l.brand.id = :brandId)
          AND (:categoryId IS NULL OR l.category.id = :categoryId)
          AND (:minPrice IS NULL OR l.basePrice >= :minPrice)
          AND (:maxPrice IS NULL OR l.basePrice <= :maxPrice)
          AND (:keyword IS NULL OR LOWER(l.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
    """)
    Page<Laptop> search(
            @Param("brandId")    Integer brandId,
            @Param("categoryId") Integer categoryId,
            @Param("minPrice")   BigDecimal minPrice,
            @Param("maxPrice")   BigDecimal maxPrice,
            @Param("keyword")    String keyword,
            Pageable pageable
    );
}
