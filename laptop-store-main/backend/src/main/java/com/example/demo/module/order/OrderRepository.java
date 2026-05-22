package com.example.demo.module.order;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderCode(String orderCode);

    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Page<Order> findByStatusOrderByCreatedAtDesc(Order.OrderStatus status, Pageable pageable);

    // Admin search: filter theo status + keyword (mã đơn, tên, SĐT)
    @Query("SELECT o FROM Order o WHERE " +
            "(:status IS NULL OR o.status = :status) AND " +
            "(:keyword IS NULL OR " +
            " LOWER(o.orderCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            " LOWER(o.recipientName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            " o.recipientPhone LIKE CONCAT('%', :keyword, '%'))")
    Page<Order> searchOrders(
            @Param("status")  Order.OrderStatus status,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    // Đếm theo trạng thái
    long countByStatus(Order.OrderStatus status);
}