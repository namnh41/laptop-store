package com.example.demo.module.product;

import com.example.demo.common.ApiResponse;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.ResponseEntity;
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
