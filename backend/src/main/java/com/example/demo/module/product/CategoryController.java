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

    // POST /categories  (Admin only)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryResponse>> create(
            @Valid @RequestBody CategoryRequest request) {

        Category category = new Category();
        category.setName(request.name);
        category.setSlug(request.name.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", "-"));
        category.setDescription(request.description);
        category.setImageUrl(request.imageUrl);
        category.setSortOrder(request.sortOrder != null ? request.sortOrder : 0);
        category.setIsActive(true);

        Category saved = categoryRepository.save(category);
        return ResponseEntity.ok(ApiResponse.success("Thêm category thành công", toResponse(saved)));
    }

    // PUT /categories/{id}  (Admin only)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
            @PathVariable Integer id,
            @Valid @RequestBody CategoryRequest request) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category không tồn tại: " + id));
        category.setName(request.name);
        category.setDescription(request.description);
        category.setImageUrl(request.imageUrl);
        if (request.sortOrder != null) category.setSortOrder(request.sortOrder);

        Category saved = categoryRepository.save(category);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thành công", toResponse(saved)));
    }

    // DELETE /categories/{id}  (Admin only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category không tồn tại: " + id));
        category.setIsActive(false);
        categoryRepository.save(category);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa category"));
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
