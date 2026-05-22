package com.example.demo.module.product;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "laptop_variants")
@Getter
@Setter
public class LaptopVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "laptop_id", nullable = false)
    private Laptop laptop;

    @Column(nullable = false, unique = true)
    private String sku;                     // "DELL-XPS15-I7-16-512-156-SLV"

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "sale_price")
    private BigDecimal salePrice;           // NULL = không giảm giá

    @Column(nullable = false)
    private Integer stock = 0;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Các option của variant này (i7, 16GB, Silver, 15.6")
    @ManyToMany
    @JoinTable(
        name = "variant_option_values",
        joinColumns = @JoinColumn(name = "variant_id"),
        inverseJoinColumns = @JoinColumn(name = "option_value_id")
    )
    private List<OptionValue> optionValues;

    // Ảnh riêng theo variant (thường là ảnh theo màu sắc)
    @OneToMany(mappedBy = "variant", cascade = CascadeType.ALL)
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

    // Helper: lấy giá hiện tại (sale_price nếu có, không thì price)
    public BigDecimal getCurrentPrice() {
        return salePrice != null ? salePrice : price;
    }
}
