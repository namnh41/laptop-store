package com.example.demo.module.product.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class OptionTypeResponse {
    public Integer id;
    public String name;
    public String displayName;
    public List<OptionValueItemResponse> values;
}
