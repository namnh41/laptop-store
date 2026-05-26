package com.example.demo.module.product.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class LaptopResponse {
    private Long id;
    private String name;
    private String slug;
    private String thumbnail;
    private String description;
    private BigDecimal basePrice;         // Giá thấp nhất để hiển thị "Từ X đồng"
    private String brandName;
    private String categoryName;
    private String panelType;
    private Boolean isTouchscreen;
    private String os;
    private BigDecimal weight;
    private List<VariantResponse> variants;
    private List<String> images;          // URL ảnh chung
    private Integer variantCount;          // Số biến thể
    private Integer brandId;
    private Integer categoryId;
    private BigDecimal avgRating;
    private Integer reviewCount;
}

