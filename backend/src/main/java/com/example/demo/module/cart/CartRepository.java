package com.example.demo.module.cart;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    // Tìm giỏ hàng của user đã đăng nhập
    Optional<Cart> findByUserId(Long userId);

    // Tìm giỏ hàng của guest theo session
    Optional<Cart> findBySessionId(String sessionId);
}
