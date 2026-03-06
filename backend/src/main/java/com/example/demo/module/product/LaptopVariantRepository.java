package com.example.demo.module.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LaptopVariantRepository extends JpaRepository<LaptopVariant, Long> {

    List<LaptopVariant> findByLaptopIdAndIsActiveTrue(Long laptopId);

    Optional<LaptopVariant> findBySku(String sku);

    boolean existsBySku(String sku);
}
