package com.example.demo.module.returns;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReturnRepository extends JpaRepository<Return, Long> {

    List<Return> findByOrderIdOrderByCreatedAtDesc(Long orderId);

    List<Return> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Return> findByOrderIdAndUserId(Long orderId, Long userId);

    boolean existsByOrderIdAndUserId(Long orderId, Long userId);

    Page<Return> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<Return> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
}
