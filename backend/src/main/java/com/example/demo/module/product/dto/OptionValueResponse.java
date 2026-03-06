package com.example.demo.module.product.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OptionValueResponse {
    private Integer id;
    private String type;                  // "RAM", "Color"
    private String displayName;           // "Dung lượng RAM"
    private String value;                 // "16GB", "Silver"
}