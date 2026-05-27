package com.example.demo.module.order;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderCode(String orderCode);

    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Page<Order> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, Order.OrderStatus status, Pageable pageable);

    Page<Order> findByStatusOrderByCreatedAtDesc(Order.OrderStatus status, Pageable pageable);

    // Admin search: filter theo status + channel + shippingMethod + keyword
    @Query("SELECT o FROM Order o WHERE " +
            "(:status IS NULL OR o.status = :status) AND " +
            "(:channel IS NULL OR o.channel = :channel OR (:channel = 'ONLINE' AND o.channel IS NULL)) AND " +
            "(:shippingMethod IS NULL OR o.shippingMethod = :shippingMethod) AND " +
            "(:keyword IS NULL OR (" +
            " LOWER(o.orderCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            " LOWER(o.recipientName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            " o.recipientPhone LIKE CONCAT('%', :keyword, '%')))")
    Page<Order> searchOrders(
            @Param("status")         Order.OrderStatus status,
            @Param("channel")        String channel,
            @Param("shippingMethod") String shippingMethod,
            @Param("keyword")        String keyword,
            Pageable pageable
    );

    // Đếm theo trạng thái
    long countByStatus(Order.OrderStatus status);

    long countByUserId(Long userId);

    @Query("SELECT COALESCE(SUM(o.total), 0) FROM Order o WHERE o.user.id = :userId AND o.status = 'DELIVERED'")
    java.math.BigDecimal sumTotalByUserId(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(o.total), 0) FROM Order o WHERE o.status = 'DELIVERED'")
    java.math.BigDecimal sumTotalRevenue();

    // Lấy số thứ tự lớn nhất trong ngày (để tránh trùng sau restart)
    @Query("SELECT MAX(o.orderCode) FROM Order o WHERE o.orderCode LIKE :prefix")
    String findMaxOrderCodeByPrefix(@Param("prefix") String prefix);

    // Lấy các đơn DRAFT còn hiệu lực (cho POS hold list)
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.status = :status AND o.expiresAt > :now ORDER BY o.createdAt DESC")
    List<Order> findActiveDrafts(@Param("status") Order.OrderStatus status, @Param("now") java.time.LocalDateTime now);

    // Lấy các đơn DRAFT đã hết hạn (cho job release)
    @Query("SELECT o FROM Order o WHERE o.status = :status AND o.expiresAt <= :now")
    List<Order> findExpiredDrafts(@Param("status") Order.OrderStatus status, @Param("now") java.time.LocalDateTime now);

    // Lấy đơn VNPay PENDING UNPAID của user (cho banner thông báo)
    @Query("SELECT o FROM Order o WHERE o.user.id = :userId AND o.paymentMethod = :method AND o.paymentStatus = :paymentStatus AND o.status = :status ORDER BY o.createdAt DESC")
    List<Order> findPendingVnpayByUserId(
            @Param("userId") Long userId,
            @Param("method") Order.PaymentMethod method,
            @Param("paymentStatus") Order.PaymentStatus paymentStatus,
            @Param("status") Order.OrderStatus status
    );

    // Lấy tất cả đơn VNPay PENDING UNPAID tạo trước cutoffTime (cho scheduler hủy tự động)
    @Query("SELECT o FROM Order o WHERE o.paymentMethod = :method AND o.paymentStatus = :paymentStatus AND o.status = :status AND o.createdAt <= :cutoffTime")
    List<Order> findExpiredPendingVnpayOrders(
            @Param("method") Order.PaymentMethod method,
            @Param("paymentStatus") Order.PaymentStatus paymentStatus,
            @Param("status") Order.OrderStatus status,
            @Param("cutoffTime") java.time.LocalDateTime cutoffTime
    );
}