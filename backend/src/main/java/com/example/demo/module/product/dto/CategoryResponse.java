package com.example.demo.module.product.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryResponse {
    public Integer id;
    public String name;
    public String slug;
    public String imageUrl;
}