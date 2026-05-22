package com.example.demo.module.product;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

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
        // Kiểm tra đã tồn tại và đang active
        if (laptopRepository.existsByNameAndIsActiveTrue(laptop.getName())) {
            throw new RuntimeException("Laptop '" + laptop.getName() + "' đã tồn tại trong hệ thống!");
        }

        // Tìm laptop đã xóa theo slug hoặc name → restore
        Optional<Laptop> deleted = laptopRepository.findBySlugIgnoreActiveStatus(laptop.getSlug());
        if (!deleted.isPresent()) {
            deleted = laptopRepository.findByNameIgnoreActiveStatus(laptop.getName());
        }
        if (deleted.isPresent() && !deleted.get().getIsActive()) {
            Laptop existing = deleted.get();
            existing.setIsActive(true);
            existing.setDeletedAt(null);
            existing.setName(laptop.getName());
            existing.setSlug(laptop.getSlug());
            if (laptop.getThumbnail() != null && !laptop.getThumbnail().isBlank())
                existing.setThumbnail(laptop.getThumbnail());
            if (laptop.getDescription() != null)
                existing.setDescription(laptop.getDescription());
            existing.setBrand(laptop.getBrand());
            existing.setCategory(laptop.getCategory());
            return laptopRepository.save(existing);
        }

        return laptopRepository.save(laptop);
    }

    @Transactional
    public Laptop updateLaptop(Long id, Laptop updated) {
        Laptop laptop = findById(id);
        laptop.setName(updated.getName());
        laptop.setDescription(updated.getDescription());
        // Chỉ update thumbnail nếu có giá trị mới
        if (updated.getThumbnail() != null && !updated.getThumbnail().isBlank()) {
            laptop.setThumbnail(updated.getThumbnail());
        }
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

    public LaptopVariant findVariantBySku(String sku) {
        return variantRepository.findBySku(sku)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy SKU: " + sku));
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
        LaptopVariant saved = variantRepository.save(variant);
        // Tự động cập nhật basePrice của laptop
        updateLaptopBasePrice(variant.getLaptop().getId());
        // Fetch lại để có đủ optionType relationship
        return variantRepository.findByIdWithOptions(saved.getId())
                .orElse(saved);
    }

    @Transactional
    public LaptopVariant updateVariantStock(Long variantId, int stock) {
        LaptopVariant variant = findVariantById(variantId);
        variant.setStock(stock);
        return variantRepository.save(variant);
    }

    @Transactional
    public LaptopVariant updateVariant(Long variantId, LaptopVariant updated) {
        LaptopVariant variant = findVariantById(variantId);
        variant.setSku(updated.getSku());
        variant.setPrice(updated.getPrice());
        variant.setSalePrice(updated.getSalePrice());
        // Không set stock từ request — stock được quản lý qua serial numbers
        variant.setIsActive(updated.getIsActive());
        // Cập nhật optionValues
        if (updated.getOptionValues() != null) {
            variant.setOptionValues(updated.getOptionValues());
        }
        LaptopVariant saved = variantRepository.save(variant);
        // Tự động cập nhật basePrice của laptop
        updateLaptopBasePrice(variant.getLaptop().getId());
        // Fetch lại để có đủ optionType relationship
        return variantRepository.findByIdWithOptions(saved.getId()).orElse(saved);
    }

    @Transactional
    public void deleteVariant(Long variantId) {
        LaptopVariant variant = findVariantById(variantId);
        Long laptopId = variant.getLaptop().getId();
        variantRepository.delete(variant);
        // Tự động cập nhật basePrice sau khi xóa
        updateLaptopBasePrice(laptopId);
    }

    @Transactional
    public void decreaseStock(Long variantId, int quantity) {
        // Stock được sync tự động qua SerialNumberService.syncStock()
        // Method này giữ lại để tương thích với code cũ
        LaptopVariant variant = findVariantById(variantId);
        int newStock = Math.max(0, variant.getStock() - quantity);
        variant.setStock(newStock);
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

    public OptionValue findOptionValueById(Integer id) {
        return optionValueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("OptionValue không tồn tại: " + id));
    }

    public List<OptionValue> getOptionValuesByType(Integer optionTypeId) {
        return optionValueRepository.findByOptionTypeIdOrderByDisplayOrderAsc(optionTypeId);
    }
}