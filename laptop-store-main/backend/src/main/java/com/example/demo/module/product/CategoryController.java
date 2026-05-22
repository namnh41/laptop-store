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
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryRepository categoryRepository;

    // GET /categories  (public)
    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAll() {
        List<CategoryResponse> categories = categoryRepository
                .findByIsActiveTrueOrderBySortOrderAsc()
                .stream().map(this::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    // ========== MAPPER ==========

    private CategoryResponse toResponse(Category category) {
        CategoryResponse dto = new CategoryResponse();
        dto.id          = category.getId();
        dto.name        = category.getName();
        dto.slug        = category.getSlug();
        dto.description = category.getDescription();
        dto.imageUrl    = category.getImageUrl();
        dto.sortOrder   = category.getSortOrder();
        return dto;
    }

    // ========== DTOs ==========

    @Getter @Setter
    static class CategoryRequest {
        @NotBlank(message = "Tên category không được để trống")
        public String name;
        public String description;
        public String imageUrl;
        public Integer sortOrder;
    }

    @Getter @Setter
    static class CategoryResponse {
        public Integer id;
        public String name;
        public String slug;
        public String description;
        public String imageUrl;
        public Integer sortOrder;
    }
}
