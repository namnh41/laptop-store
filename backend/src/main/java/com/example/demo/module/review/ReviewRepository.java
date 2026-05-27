package com.example.demo.module.review;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByLaptopIdAndStatusOrderByCreatedAtDesc(Long laptopId, String status, Pageable pageable);

    List<Review> findByUserIdOrderByCreatedAtDesc(Long userId);

    boolean existsByUserIdAndLaptopId(Long userId, Long laptopId);

    Optional<Review> findByUserIdAndLaptopId(Long userId, Long laptopId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.laptop.id = :laptopId AND r.status = 'VISIBLE'")
    Double calcAvgRating(@Param("laptopId") Long laptopId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.laptop.id = :laptopId AND r.status = 'VISIBLE'")
    Long countVisible(@Param("laptopId") Long laptopId);

    @Query("SELECT r.rating, COUNT(r) FROM Review r WHERE r.laptop.id = :laptopId AND r.status = 'VISIBLE' GROUP BY r.rating")
    List<Object[]> countByRating(@Param("laptopId") Long laptopId);

    Page<Review> findByLaptopIdAndStatusAndRatingOrderByCreatedAtDesc(Long laptopId, String status, Integer rating, Pageable pageable);
}
