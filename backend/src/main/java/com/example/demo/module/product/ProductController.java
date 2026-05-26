package com.example.demo.module.product;

import com.example.demo.common.ApiResponse;
import com.example.demo.module.product.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/laptops")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // ==================== PUBLIC ====================

    // GET /laptops?brandId=1&categoryId=2&minPrice=10000000&keyword=dell&page=0&size=12&sort=price
    @GetMapping
    public ResponseEntity<ApiResponse<Page<LaptopResponse>>> getAll(
            @RequestParam(required = false) Integer brandId,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort.Direction dir = direction.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        PageRequest pageable = PageRequest.of(page, size, Sort.by(dir, sort));

        Page<LaptopResponse> result = productService
                .search(brandId, categoryId, minPrice, maxPrice, keyword, pageable)
                .map(this::toResponse);

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // GET /laptops/option-types — lấy tất cả option types kèm values (phải đặt TRƯỚC /{slug})
    @GetMapping("/option-types")
    public ResponseEntity<ApiResponse<List<OptionTypeResponse>>> getOptionTypes() {
        List<OptionTypeResponse> result = productService.getAllOptionTypes().stream().map(ot -> {
            OptionTypeResponse dto = new OptionTypeResponse();
            dto.id          = ot.getId();
            dto.name        = ot.getName();
            dto.displayName = ot.getDisplayName();
            dto.values      = productService.getOptionValuesByType(ot.getId()).stream().map(ov -> {
                OptionValueItemResponse item = new OptionValueItemResponse();
                item.id    = ov.getId();
                item.value = ov.getValue();
                return item;
            }).collect(Collectors.toList());
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // GET /laptops/id/{id} — lấy laptop theo id (cho trang detail admin)
    @GetMapping("/id/{id}")
    public ResponseEntity<ApiResponse<LaptopResponse>> getById(@PathVariable Long id) {
        Laptop laptop = productService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(toDetailResponse(laptop)));
    }

    // GET /laptops/{slug}
    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<LaptopResponse>> getBySlug(@PathVariable String slug) {
        Laptop laptop = productService.findBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(toDetailResponse(laptop)));
    }

    // GET /laptops/brands
    @GetMapping("/brands")
    public ResponseEntity<ApiResponse<List<BrandResponse>>> getBrands() {
        List<BrandResponse> brands = productService.getAllBrands()
                .stream().map(this::toBrandResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(brands));
    }

    // GET /laptops/categories
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategories() {
        List<CategoryResponse> categories = productService.getAllCategories()
                .stream().map(this::toCategoryResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    // GET /laptops/variants/by-sku/{sku} — POS tìm variant theo SKU
    @GetMapping("/variants/by-sku/{sku}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getVariantBySku(@PathVariable String sku) {
        LaptopVariant variant = productService.findVariantBySku(sku.toUpperCase());
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("id",        variant.getId());
        result.put("sku",       variant.getSku());
        result.put("laptopId",  variant.getLaptop().getId());
        result.put("variantInfo", variant.getOptionValues().stream()
                .map(ov -> ov.getValue()).collect(java.util.stream.Collectors.joining(" / ")));
        result.put("price",     variant.getPrice());
        result.put("salePrice", variant.getSalePrice());
        result.put("stock",     variant.getStock());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // GET /laptops/{id}/variants
    @GetMapping("/{id}/variants")
    public ResponseEntity<ApiResponse<List<VariantResponse>>> getVariants(@PathVariable Long id) {
        List<VariantResponse> variants = productService.getVariantsByLaptopId(id)
                .stream().map(this::toVariantResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(variants));
    }

    // ==================== ADMIN ONLY ====================

    // POST /laptops
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<LaptopResponse>> create(
            @Valid @RequestBody LaptopRequest request) {

        Laptop laptop = toEntity(request);
        Laptop saved = productService.createLaptop(laptop);
        String msg = saved.getIsActive() != null && saved.getCreatedAt() != null
                && saved.getCreatedAt().isBefore(java.time.LocalDateTime.now().minusSeconds(5))
                ? "Đã khôi phục laptop đã xóa trước đó"
                : "Thêm laptop thành công";
        return ResponseEntity.ok(ApiResponse.success(msg, toDetailResponse(saved)));
    }

    // PUT /laptops/{id}
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<LaptopResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody LaptopRequest request) {

        Laptop updated = productService.updateLaptop(id, toEntity(request));
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thành công", toDetailResponse(updated)));
    }

    // DELETE /laptops/{id}
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        productService.softDeleteLaptop(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa laptop thành công"));
    }

    // POST /laptops/{id}/variants
    @PostMapping("/{id}/variants")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<VariantResponse>> createVariant(
            @PathVariable Long id,
            @Valid @RequestBody VariantRequest request) {

        Laptop laptop = productService.findById(id);

        LaptopVariant variant = new LaptopVariant();
        variant.setLaptop(laptop);
        variant.setSku(request.sku);
        variant.setPrice(request.price);
        variant.setSalePrice(request.salePrice);
        variant.setStock(request.stock);

        // Map optionValueIds → OptionValue entities (fetch từ DB để có đủ relationship)
        List<OptionValue> optionValues = request.optionValueIds.stream()
                .map(productService::findOptionValueById)
                .collect(Collectors.toList());
        variant.setOptionValues(optionValues);

        LaptopVariant saved = productService.createVariant(variant);
        return ResponseEntity.ok(ApiResponse.success("Thêm variant thành công", toVariantResponse(saved)));
    }

    // GET /laptops/variants/{variantId}/laptop-id — lấy laptopId từ variantId
    @GetMapping("/variants/{variantId}/laptop-id")
    public ResponseEntity<ApiResponse<Long>> getLaptopIdByVariant(@PathVariable Long variantId) {
        LaptopVariant variant = productService.findVariantById(variantId);
        return ResponseEntity.ok(ApiResponse.success(variant.getLaptop().getId()));
    }

    // PUT /laptops/variants/{variantId}
    @PutMapping("/variants/{variantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<VariantResponse>> updateVariant(
            @PathVariable Long variantId,
            @Valid @RequestBody VariantRequest request) {

        // Map optionValueIds → OptionValue entities
        List<OptionValue> optionValues = request.optionValueIds.stream()
                .map(productService::findOptionValueById)
                .collect(Collectors.toList());

        LaptopVariant updated = new LaptopVariant();
        updated.setSku(request.sku);
        updated.setPrice(request.price);
        updated.setSalePrice(request.salePrice);
        updated.setStock(request.stock);
        updated.setOptionValues(optionValues);
        updated.setIsActive(true);

        LaptopVariant saved = productService.updateVariant(variantId, updated);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật variant thành công", toVariantResponse(saved)));
    }

    // DELETE /laptops/variants/{variantId}
    @DeleteMapping("/variants/{variantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Void>> deleteVariant(@PathVariable Long variantId) {
        productService.deleteVariant(variantId);
        return ResponseEntity.ok(ApiResponse.success("Xóa variant thành công"));
    }

    // PATCH /laptops/variants/{variantId}/stock
    @PatchMapping("/variants/{variantId}/stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Void>> updateStock(
            @PathVariable Long variantId,
            @RequestParam int stock) {

        productService.updateVariantStock(variantId, stock);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật tồn kho thành công"));
    }

    // ==================== MAPPER ====================

    private LaptopResponse toResponse(Laptop laptop) {
        LaptopResponse dto = new LaptopResponse();
        dto.setId(laptop.getId());
        dto.setName(laptop.getName());
        dto.setSlug(laptop.getSlug());
        dto.setThumbnail(laptop.getThumbnail());
        dto.setBasePrice(laptop.getBasePrice());
        dto.setBrandName(laptop.getBrand().getName());
        dto.setBrandId(laptop.getBrand().getId());
        dto.setCategoryName(laptop.getCategory().getName());
        dto.setCategoryId(laptop.getCategory().getId());
        // Đếm số variant active
        int count = laptop.getVariants() == null ? 0 :
                (int) laptop.getVariants().stream().filter(v -> v.getIsActive()).count();
        dto.setVariantCount(count);
        dto.setAvgRating(laptop.getAvgRating());
        dto.setReviewCount(laptop.getReviewCount());
        return dto;
    }

    private LaptopResponse toDetailResponse(Laptop laptop) {
        LaptopResponse dto = toResponse(laptop);
        dto.setDescription(laptop.getDescription());
        dto.setPanelType(laptop.getPanelType());
        dto.setIsTouchscreen(laptop.getIsTouchscreen());
        dto.setOs(laptop.getOs());
        dto.setWeight(laptop.getWeight());

        if (laptop.getVariants() != null) {
            dto.setVariants(laptop.getVariants().stream()
                    .filter(v -> v.getIsActive())
                    .map(this::toVariantResponse)
                    .collect(Collectors.toList()));
        }

        if (laptop.getImages() != null) {
            dto.setImages(laptop.getImages().stream()
                    .filter(img -> img.getVariant() == null) // chỉ lấy ảnh chung
                    .sorted((a, b) -> a.getSortOrder() - b.getSortOrder())
                    .map(LaptopImage::getImageUrl)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    private VariantResponse toVariantResponse(LaptopVariant variant) {
        VariantResponse dto = new VariantResponse();
        dto.setId(variant.getId());
        dto.setSku(variant.getSku());
        dto.setPrice(variant.getPrice());
        dto.setSalePrice(variant.getSalePrice());
        dto.setCurrentPrice(variant.getCurrentPrice());
        dto.setStock(variant.getStock());

        if (variant.getOptionValues() != null) {
            List<OptionValueResponse> options = variant.getOptionValues().stream().map(ov -> {
                OptionValueResponse ovDto = new OptionValueResponse();
                ovDto.setId(ov.getId());
                // Null-safe: fetch optionType nếu có
                if (ov.getOptionType() != null) {
                    ovDto.setType(ov.getOptionType().getName());
                    ovDto.setDisplayName(ov.getOptionType().getDisplayName());
                }
                ovDto.setValue(ov.getValue());
                return ovDto;
            }).collect(Collectors.toList());
            dto.setOptions(options);

            // Set variantInfo để hiện cột cấu hình trong Admin
            String variantInfo = options.stream()
                    .filter(o -> o.getDisplayName() != null && o.getValue() != null)
                    .map(o -> o.getDisplayName() + ": " + o.getValue())
                    .collect(Collectors.joining(" | "));
            dto.setVariantInfo(variantInfo);
        }

        if (variant.getImages() != null) {
            dto.setImages(variant.getImages().stream()
                    .map(LaptopImage::getImageUrl)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    private BrandResponse toBrandResponse(Brand brand) {
        BrandResponse dto = new BrandResponse();
        dto.id      = brand.getId();
        dto.name    = brand.getName();
        dto.slug    = brand.getSlug();
        dto.logoUrl = brand.getLogoUrl();
        return dto;
    }

    private CategoryResponse toCategoryResponse(Category category) {
        CategoryResponse dto = new CategoryResponse();
        dto.id       = category.getId();
        dto.name     = category.getName();
        dto.slug     = category.getSlug();
        dto.imageUrl = category.getImageUrl();
        return dto;
    }

    private Laptop toEntity(LaptopRequest request) {
        Laptop laptop = new Laptop();
        laptop.setName(request.name);
        laptop.setDescription(request.description);
        laptop.setThumbnail(request.thumbnail);
        laptop.setPanelType(request.panelType);
        laptop.setIsTouchscreen(request.isTouchscreen != null && request.isTouchscreen);
        laptop.setOs(request.os);
        laptop.setWeight(request.weight);
        laptop.setBasePrice(request.basePrice != null ? request.basePrice : BigDecimal.ZERO);

        Brand brand = new Brand();
        brand.setId(request.brandId);
        laptop.setBrand(brand);

        Category category = new Category();
        category.setId(request.categoryId);
        laptop.setCategory(category);

        // Tạo slug từ tên (VD: "Dell XPS 15" → "dell-xps-15")
        laptop.setSlug(request.name.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", "-"));

        return laptop;
    }
}