package com.example.demo.module.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("SELECT oi FROM OrderItem oi JOIN oi.order o " +
           "WHERE o.user.id = :userId AND o.status = 'DELIVERED' AND o.updatedAt >= :since " +
           "ORDER BY o.updatedAt DESC")
    List<OrderItem> findDeliveredItemsForUser(
            @Param("userId") Long userId,
            @Param("since") LocalDateTime since);
}
