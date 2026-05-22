package com.example.demo.module.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OptionValueRepository extends JpaRepository<OptionValue, Integer> {

    List<OptionValue> findByOptionTypeIdOrderByDisplayOrderAsc(Integer optionTypeId);
}
