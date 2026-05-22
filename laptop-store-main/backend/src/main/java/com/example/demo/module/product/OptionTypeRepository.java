package com.example.demo.module.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OptionTypeRepository extends JpaRepository<OptionType, Integer> {

    Optional<OptionType> findByName(String name);

    List<OptionType> findAllByOrderBySortOrderAsc();
}
