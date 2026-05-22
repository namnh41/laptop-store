package com.example.demo.module.product;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "option_values",
       uniqueConstraints = @UniqueConstraint(columnNames = {"option_type_id", "value"}))
@Getter
@Setter
public class OptionValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "option_type_id", nullable = false)
    private OptionType optionType;

    @Column(nullable = false)
    private String value;                   // "16GB", "Silver", "i7-13700H"

    @Column(name = "display_order")
    private Integer displayOrder = 0;
}
