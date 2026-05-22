package com.example.demo.module.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class VariantRequest {
    @NotBlank(message = "SKU không được để trống")
    public String sku;

    @NotNull
    @Positive(message = "Giá phải lớn hơn 0")
    public BigDecimal price;

    public BigDecimal salePrice;

    // stock quản lý qua serial numbers, không validate
    public Integer stock = 0;

    @NotNull(message = "Phải chọn ít nhất 1 option")
    public List<Integer> optionValueIds;  // [1, 5, 10] (id của RAM, Storage, Color...)
}