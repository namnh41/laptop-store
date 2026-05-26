package com.example.demo.module.order;

import com.example.demo.module.product.LaptopVariant;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter
@Setter
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false)
    private LaptopVariant variant;

    @Column(name = "laptop_name", nullable = false)
    private String laptopName;

    @Column(name = "variant_info", nullable = false)
    private String variantInfo;

    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private Integer quantity = 1;

    @Column(nullable = false)
    private BigDecimal subtotal;

    @Column(length = 100)
    private String serialNumber;   // Lưu lại để tra cứu bảo hành

    @Column(name = "warranty_months", nullable = false)
    private Integer warrantyMonths = 6; // 6 = miễn phí, 12 = +5%, 24 = +10%

    @Column(name = "warranty_fee", nullable = false)
    private java.math.BigDecimal warrantyFee = java.math.BigDecimal.ZERO;
}