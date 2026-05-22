package com.example.demo.module.product.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class VariantResponse {
    private Long id;
    private String sku;
    private BigDecimal price;
    private BigDecimal salePrice;
    private BigDecimal currentPrice;      // salePrice nếu có, không thì price
    private Integer stock;
    private List<OptionValueResponse> options; // [{type: "RAM", value: "16GB"}, ...]
    private List<String> images;          // Ảnh riêng theo màu
    private String variantInfo; // "CPU: i7 | RAM: 16GB | Storage: 512GB"
}