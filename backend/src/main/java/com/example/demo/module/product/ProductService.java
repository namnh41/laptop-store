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

    @Transactional
    public Laptop createLaptop(Laptop laptop) {
        return laptopRepository.save(laptop);
    }

    @Transactional
    public Laptop updateLaptop(Long id, Laptop updated) {
        Laptop laptop = findById(id);
        laptop.setName(updated.getName());
        laptop.setDescription(updated.getDescription());
        laptop.setThumbnail(updated.getThumbnail());
        laptop.setPanelType(updated.getPanelType());
        laptop.setIsTouchscreen(updated.getIsTouchscreen());
        laptop.setOs(updated.getOs());
        laptop.setWeight(updated.getWeight());
        laptop.setBasePrice(updated.getBasePrice());
        laptop.setIsActive(updated.getIsActive());
        laptop.setBrand(updated.getBrand());
        laptop.setCategory(updated.getCategory());
        return laptopRepository.save(laptop);
    }

    @Transactional
    public void softDeleteLaptop(Long id) {
        Laptop laptop = findById(id);
        laptop.setDeletedAt(java.time.LocalDateTime.now());
        laptop.setIsActive(false);
        laptopRepository.save(laptop);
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
    public LaptopVariant createVariant(LaptopVariant variant) {
        if (variantRepository.existsBySku(variant.getSku())) {
            throw new RuntimeException("SKU đã tồn tại: " + variant.getSku());
        }
        return variantRepository.save(variant);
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

    // ==================== BRAND & CATEGORY ====================

    public List<Brand> getAllBrands() {
        return brandRepository.findByIsActiveTrue();
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findByIsActiveTrueOrderBySortOrderAsc();
    }

    public Brand findBrandById(Integer id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Brand không tồn tại: " + id));
    }

    public Category findCategoryById(Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category không tồn tại: " + id));
    }

    // ==================== OPTIONS ====================

    public List<OptionType> getAllOptionTypes() {
        return optionTypeRepository.findAllByOrderBySortOrderAsc();
    }

    public List<OptionValue> getOptionValuesByType(Integer optionTypeId) {
        return optionValueRepository.findByOptionTypeIdOrderByDisplayOrderAsc(optionTypeId);
    }
}
