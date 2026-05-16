package com.example.demo.module.coupon;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupons")
@Getter @Setter
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String code;

    @Column(nullable = false)
    private String description;

    // PERCENT hoặc FIXED
    @Column(nullable = false, length = 10)
    private String discountType;

    @Column(nullable = false)
    private BigDecimal discountValue;

    // Giảm tối đa (chỉ áp dụng khi discountType = PERCENT)
    private BigDecimal maxDiscount;

    // Đơn hàng tối thiểu để áp dụng
    private BigDecimal minOrderAmount;

    // Số lần sử dụng tối đa (null = không giới hạn)
    private Integer usageLimit;

    // Số lần đã dùng
    @Column(nullable = false)
    private Integer usedCount = 0;

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    @Column(nullable = false)
    private Boolean isActive = true;

    @Column(nullable = false, length = 20)
    private String couponType = "GENERAL"; // GENERAL, WELCOME, BIRTHDAY, BRAND, CATEGORY

    @Column(name = "brand_id")
    private Integer brandId;   // Giới hạn theo thương hiệu

    @Column(name = "category_id")
    private Integer categoryId; // Giới hạn theo danh mục

    @Column(nullable = false)
    private Boolean autoIssue = false; // Tự động phát cho user

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}