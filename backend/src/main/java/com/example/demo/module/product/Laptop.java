package com.example.demo.module.product;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "laptops")
@Getter
@Setter
@SQLRestriction("deleted_at IS NULL")
public class Laptop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(name = "sku_prefix")
    private String skuPrefix;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "LONGTEXT")
    private String thumbnail;

    // Thông số chung (không đổi theo variant)
    @Column(name = "panel_type")
    private String panelType;               // IPS, OLED, TN

    @Column(name = "is_touchscreen")
    private Boolean isTouchscreen = false;

    private String os;

    private BigDecimal weight;

    // Giá thấp nhất để hiển thị "Từ X đồng"
    @Column(name = "base_price", nullable = false)
    private BigDecimal basePrice;

    @Column(name = "avg_rating")
    private BigDecimal avgRating = BigDecimal.ZERO;

    @Column(name = "review_count")
    private Integer reviewCount = 0;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // Relationships
    @OneToMany(mappedBy = "laptop", cascade = CascadeType.ALL)
    private List<LaptopVariant> variants;

    @OneToMany(mappedBy = "laptop", cascade = CascadeType.ALL)
    private List<LaptopImage> images;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}