package com.example.demo.module.review;

import com.example.demo.common.ApiResponse;
import com.example.demo.module.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // POST /reviews — tạo đánh giá
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            @RequestAttribute User currentUser,
            @RequestBody CreateReviewRequest req) {
        Review review = reviewService.createReview(currentUser,
                req.orderItemId, req.rating, req.title, req.content);
        return ResponseEntity.ok(ApiResponse.success("Đánh giá thành công", toReviewResponse(review)));
    }

    // GET /reviews/laptop/{laptopId} — public, hỗ trợ lọc theo rating
    @GetMapping("/laptop/{laptopId}")
    public ResponseEntity<ApiResponse<Page<ReviewResponse>>> getLaptopReviews(
            @PathVariable Long laptopId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Integer rating) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getLaptopReviews(laptopId, page, rating)));
    }

    // GET /reviews/laptop/{laptopId}/stats — thống kê phân bố sao
    @GetMapping("/laptop/{laptopId}/stats")
    public ResponseEntity<ApiResponse<ReviewStatsResponse>> getLaptopStats(@PathVariable Long laptopId) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getLaptopStats(laptopId)));
    }

    // GET /reviews/my — đánh giá của tôi
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getMyReviews(
            @RequestAttribute User currentUser) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getMyReviews(currentUser.getId())));
    }

    // GET /reviews/eligible — các sản phẩm đủ điều kiện đánh giá
    @GetMapping("/eligible")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<List<ReviewService.EligibleItemDto>>> getEligibleItems(
            @RequestAttribute User currentUser) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getEligibleItems(currentUser)));
    }

    public static ReviewResponse toReviewResponse(Review r) {
        ReviewResponse dto = new ReviewResponse();
        dto.id = r.getId();
        dto.laptopId = r.getLaptop().getId();
        dto.laptopName = r.getLaptop().getName();
        dto.userName = r.getUser().getFullName();
        dto.rating = r.getRating();
        dto.title = r.getTitle();
        dto.content = r.getContent();
        dto.createdAt = r.getCreatedAt();
        return dto;
    }

    // ---------- DTOs ----------

    public static class ReviewStatsResponse {
        public Double avgRating;
        public Long reviewCount;
        public Map<Integer, Long> distribution;
    }

    public static class CreateReviewRequest {
        public Long orderItemId;
        public int rating;
        public String title;
        public String content;
    }

    public static class ReviewResponse {
        public Long id;
        public Long laptopId;
        public String laptopName;
        public String userName;
        public Integer rating;
        public String title;
        public String content;
        public LocalDateTime createdAt;
    }
}
