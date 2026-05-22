package com.example.demo.module.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface LaptopVariantRepository extends JpaRepository<LaptopVariant, Long> {

    // Fetch kèm optionValues và optionType để tránh null
    @Query("SELECT DISTINCT v FROM LaptopVariant v " +
            "LEFT JOIN FETCH v.optionValues ov " +
            "LEFT JOIN FETCH ov.optionType " +
            "WHERE v.laptop.id = :laptopId AND v.isActive = true")
    List<LaptopVariant> findByLaptopIdAndIsActiveTrue(@Param("laptopId") Long laptopId);

    Optional<LaptopVariant> findBySku(String sku);

    // Fetch kèm optionValues + optionType theo id
    @Query("SELECT v FROM LaptopVariant v " +
            "LEFT JOIN FETCH v.optionValues ov " +
            "LEFT JOIN FETCH ov.optionType " +
            "WHERE v.id = :id")
    Optional<LaptopVariant> findByIdWithOptions(@Param("id") Long id);

    boolean existsBySku(String sku);

    // Lấy giá thấp nhất trong các variant còn active của 1 laptop
    // Ưu tiên salePrice nếu có, không thì dùng price
    @Query("SELECT MIN(CASE WHEN v.salePrice IS NOT NULL THEN v.salePrice ELSE v.price END) " +
            "FROM LaptopVariant v WHERE v.laptop.id = :laptopId AND v.isActive = true")
    Optional<BigDecimal> findMinPriceByLaptopId(Long laptopId);
}