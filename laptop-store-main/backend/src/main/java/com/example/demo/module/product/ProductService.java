package com.example.demo.module.product;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final LaptopRepository laptopRepository;
    private final LaptopVariantRepository variantRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final OptionTypeRepository optionTypeRepository;
    private final OptionValueRepository optionValueRepository;

    // ==================== LAPTOP ====================

    public Page<Laptop> search(Integer brandId, Integer categoryId,
                               BigDecimal minPrice, BigDecimal maxPrice,
                               String keyword, Pageable pageable) {
        return laptopRepository.search(brandId, categoryId, minPrice, maxPrice, keyword, pageable);
    }

    public Laptop findById(Long id) {
        return laptopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Laptop không tồn tại: " + id));
    }

    public Laptop findBySlug(String slug) {
        return laptopRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Laptop không tồn tại: " + slug));
    }

    // ==================== VARIANT ====================

    public List<LaptopVariant> getVariantsByLaptopId(Long laptopId) {
        return variantRepository.findByLaptopIdAndIsActiveTrue(laptopId);
    }

    public LaptopVariant findVariantById(Long variantId) {
        return variantRepository.findById(variantId)
                .orElseThrow(() -> new RuntimeException("Variant không tồn tại: " + variantId));
    }

    @Transactional
    public LaptopVariant updateVariantStock(Long variantId, int stock) {
        LaptopVariant variant = findVariantById(variantId);
        variant.setStock(stock);
        return variantRepository.save(variant);
    }


    @Transactional
    public void decreaseStock(Long variantId, int quantity) {
        LaptopVariant variant = findVariantById(variantId);
        if (variant.getStock() < quantity) {
            throw new RuntimeException("Không đủ hàng trong kho");
        }
        variant.setStock(variant.getStock() - quantity);
        variantRepository.save(variant);
    }

    // Tự động cập nhật basePrice = giá thấp nhất trong các variants
    @Transactional
    public void updateLaptopBasePrice(Long laptopId) {
        variantRepository.findMinPriceByLaptopId(laptopId).ifPresent(minPrice -> {
            Laptop laptop = findById(laptopId);
            laptop.setBasePrice(minPrice);
            laptopRepository.save(laptop);
        });
    }

    // ==================== BRAND & CATEGORY ====================

    public List<Brand> getAllBrands() {
        return brandRepository.findByIsActiveTrue();
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findByIsActiveTrueOrderBySortOrderAsc();
    }


    // ==================== OPTIONS ====================

    public List<OptionType> getAllOptionTypes() {
        return optionTypeRepository.findAllByOrderBySortOrderAsc();
    }

    public OptionValue findOptionValueById(Integer id) {
        return optionValueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("OptionValue không tồn tại: " + id));
    }

    public List<OptionValue> getOptionValuesByType(Integer optionTypeId) {
        return optionValueRepository.findByOptionTypeIdOrderByDisplayOrderAsc(optionTypeId);
    }
}