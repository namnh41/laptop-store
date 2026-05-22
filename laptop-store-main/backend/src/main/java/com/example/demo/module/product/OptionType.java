package com.example.demo.module.product;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "option_types")
@Getter
@Setter
public class OptionType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String name;                    // "RAM", "CPU", "Color"

    @Column(name = "display_name", nullable = false)
    private String displayName;            // "Dung lượng RAM", "Màu sắc"

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @OneToMany(mappedBy = "optionType", cascade = CascadeType.ALL)
    private List<OptionValue> optionValues;
}
