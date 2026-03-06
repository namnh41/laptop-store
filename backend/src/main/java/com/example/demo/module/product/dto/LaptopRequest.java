package com.example.demo.module.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LaptopRequest {
    @NotBlank(message = "Tên không được để trống")
    public String name;

    @NotNull(message = "Brand không được để trống")
    public Integer brandId;

    @NotNull(message = "Category không được để trống")
    public Integer categoryId;

    public String description;
    public String thumbnail;
    public String panelType;
    public Boolean isTouchscreen;
    public String os;
    public BigDecimal weight;

    @NotNull @Positive(message = "Giá phải lớn hơn 0")
    public BigDecimal basePrice;
}