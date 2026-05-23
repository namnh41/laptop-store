package com.example.demo.module.serial;

import com.example.demo.module.order.OrderItem;
import com.example.demo.module.product.LaptopVariant;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "serial_numbers")
@Getter @Setter
public class SerialNumber {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false)
    private LaptopVariant variant;

    @Column(unique = true, nullable = false, length = 100)
    private String serialNumber;

    @Column(nullable = false)
    private BigDecimal importPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.AVAILABLE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_item_id")
    private OrderItem orderItem;

    private String note;

    @Column(name = "hold_id")
    private Long holdId;   // ID của order DRAFT đang giữ serial này

    @Column(name = "cart_hold_expires_at")
    private java.time.LocalDateTime cartHoldExpiresAt; // Hết hạn cart hold

    @Column(nullable = false, updatable = false)
    private LocalDateTime importedAt = LocalDateTime.now();

    private LocalDateTime soldAt;

    public enum Status {
        AVAILABLE,  // Còn hàng
        SOLD,       // Đã bán
        DEFECTIVE,  // Lỗi / hỏng
        RETURNED    // Trả hàng
    }
}