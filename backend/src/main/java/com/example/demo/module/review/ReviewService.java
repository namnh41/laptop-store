package com.example.demo.module.review;

import com.example.demo.module.order.OrderItem;
import com.example.demo.module.order.OrderItemRepository;
import com.example.demo.module.product.Laptop;
import com.example.demo.module.product.LaptopRepository;
import com.example.demo.module.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderItemRepository orderItemRepository;
    private final LaptopRepository laptopRepository;

    private static final int REVIEW_WINDOW_DAYS = 15;

    @Transactional
    public Review createReview(User user, Long orderItemId, int rating, String title, String content) {
        OrderItem orderItem = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm đặt hàng"));

        if (!orderItem.getOrder().getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Bạn không có quyền đánh giá đơn hàng này");
        }

        if (!"DELIVERED".equals(orderItem.getOrder().getStatus().name())) {
            throw new RuntimeException("Chỉ có thể đánh giá sau khi nhận hàng");
        }

        LocalDateTime deadline = orderItem.getOrder().getUpdatedAt().plusDays(REVIEW_WINDOW_DAYS);
        if (LocalDateTime.now().isAfter(deadline)) {
            throw new RuntimeException("Đã hết thời hạn đánh giá (15 ngày sau khi nhận hàng)");
        }

        Long laptopId = orderItem.getVariant().getLaptop().getId();
        if (reviewRepository.existsByUserIdAndLaptopId(user.getId(), laptopId)) {
            throw new RuntimeException("Bạn đã đánh giá sản phẩm này rồi");
        }

        if (rating < 1 || rating > 5) {
            throw new RuntimeException("Đánh giá phải từ 1 đến 5 sao");
        }

        Laptop laptop = laptopRepository.findById(laptopId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        Review review = new Review();
        review.setUser(user);
        review.setLaptop(laptop);
        review.setOrderItem(orderItem);
        review.setRating(rating);
        review.setTitle(title);
        review.setContent(content);
        review.setStatus("VISIBLE");
        reviewRepository.save(review);

        updateLaptopStats(laptop);
        return review;
    }

    @Transactional(readOnly = true)
    public Page<ReviewController.ReviewResponse> getLaptopReviews(Long laptopId, int page, Integer rating) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by("createdAt").descending());
        if (rating != null && rating >= 1 && rating <= 5) {
            return reviewRepository.findByLaptopIdAndStatusAndRatingOrderByCreatedAtDesc(
                    laptopId, "VISIBLE", rating, pageable)
                    .map(ReviewController::toReviewResponse);
        }
        return reviewRepository.findByLaptopIdAndStatusOrderByCreatedAtDesc(
                laptopId, "VISIBLE", pageable)
                .map(ReviewController::toReviewResponse);
    }

    @Transactional(readOnly = true)
    public ReviewController.ReviewStatsResponse getLaptopStats(Long laptopId) {
        Double avg = reviewRepository.calcAvgRating(laptopId);
        Long count = reviewRepository.countVisible(laptopId);
        List<Object[]> dist = reviewRepository.countByRating(laptopId);

        java.util.Map<Integer, Long> distribution = new java.util.LinkedHashMap<>();
        for (int i = 5; i >= 1; i--) distribution.put(i, 0L);
        for (Object[] row : dist) {
            int star = ((Number) row[0]).intValue();
            long cnt = ((Number) row[1]).longValue();
            distribution.put(star, cnt);
        }

        ReviewController.ReviewStatsResponse resp = new ReviewController.ReviewStatsResponse();
        resp.avgRating = avg == null ? 0.0 : Math.round(avg * 10.0) / 10.0;
        resp.reviewCount = count == null ? 0L : count;
        resp.distribution = distribution;
        return resp;
    }

    @Transactional(readOnly = true)
    public List<ReviewController.ReviewResponse> getMyReviews(Long userId) {
        return reviewRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(ReviewController::toReviewResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EligibleItemDto> getEligibleItems(User user) {
        LocalDateTime since = LocalDateTime.now().minusDays(REVIEW_WINDOW_DAYS);
        List<OrderItem> items = orderItemRepository.findDeliveredItemsForUser(user.getId(), since);

        Set<Long> reviewedLaptopIds = reviewRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(r -> r.getLaptop().getId()).collect(Collectors.toSet());

        return items.stream()
                .filter(item -> !reviewedLaptopIds.contains(item.getVariant().getLaptop().getId()))
                .map(item -> {
                    EligibleItemDto dto = new EligibleItemDto();
                    dto.orderItemId = item.getId();
                    dto.orderCode = item.getOrder().getOrderCode();
                    dto.laptopId = item.getVariant().getLaptop().getId();
                    dto.laptopName = item.getLaptopName();
                    dto.variantInfo = item.getVariantInfo();
                    dto.deliveredAt = item.getOrder().getUpdatedAt();
                    dto.deadlineAt = item.getOrder().getUpdatedAt().plusDays(REVIEW_WINDOW_DAYS);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    private void updateLaptopStats(Laptop laptop) {
        Double avg = reviewRepository.calcAvgRating(laptop.getId());
        Long count = reviewRepository.countVisible(laptop.getId());
        laptop.setAvgRating(avg == null ? BigDecimal.ZERO
                : BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        laptop.setReviewCount(count == null ? 0 : count.intValue());
        laptopRepository.save(laptop);
    }

    public static class EligibleItemDto {
        public Long orderItemId;
        public String orderCode;
        public Long laptopId;
        public String laptopName;
        public String variantInfo;
        public LocalDateTime deliveredAt;
        public LocalDateTime deadlineAt;
    }
}
