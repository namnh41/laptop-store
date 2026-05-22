package com.example.demo.module.product;

import com.example.demo.common.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/brands")
@RequiredArgsConstructor
public class BrandController {

    private final BrandRepository brandRepository;

    // GET /brands  (public)
    @GetMapping
    public ResponseEntity<ApiResponse<List<BrandResponse>>> getAll() {
        List<BrandResponse> brands = brandRepository.findByIsActiveTrue()
                .stream().map(this::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(brands));
    }

    // POST /brands  (Admin only)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BrandResponse>> create(
            @Valid @RequestBody BrandRequest request) {

        Brand brand = new Brand();
        brand.setName(request.name);
        brand.setSlug(request.name.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", "-"));
        brand.setLogoUrl(request.logoUrl);
        brand.setIsActive(true);

        Brand saved = brandRepository.save(brand);
        return ResponseEntity.ok(ApiResponse.success("Thêm brand thành công", toResponse(saved)));
    }

    // PUT /brands/{id}  (Admin only)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BrandResponse>> update(
            @PathVariable Integer id,
            @Valid @RequestBody BrandRequest request) {

        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Brand không tồn tại: " + id));
        brand.setName(request.name);
        brand.setLogoUrl(request.logoUrl);

        Brand saved = brandRepository.save(brand);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thành công", toResponse(saved)));
    }

    // DELETE /brands/{id}  (Admin only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Brand không tồn tại: " + id));
        brand.setIsActive(false);
        brandRepository.save(brand);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa brand"));
    }

    // ========== MAPPER ==========

    private BrandResponse toResponse(Brand brand) {
        BrandResponse dto = new BrandResponse();
        dto.id      = brand.getId();
        dto.name    = brand.getName();
        dto.slug    = brand.getSlug();
        dto.logoUrl = brand.getLogoUrl();
        return dto;
    }

    // ========== DTOs ==========

    @Getter @Setter
    static class BrandRequest {
        @NotBlank(message = "Tên brand không được để trống")
        public String name;
        public String logoUrl;
    }

    @Getter @Setter
    static class BrandResponse {
        public Integer id;
        public String name;
        public String slug;
        public String logoUrl;
    }
}
