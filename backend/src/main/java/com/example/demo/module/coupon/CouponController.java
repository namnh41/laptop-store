package com.example.demo.module.coupon;

import com.example.demo.common.ApiResponse;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    // GET /coupons — Admin xem danh sách
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Page<Coupon>>> getAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.success(couponService.search(keyword, pageable)));
    }

    // POST /coupons/validate — Client kiểm tra mã khi checkout
    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validate(
            @RequestBody Map<String, Object> body) {
        String code       = (String) body.get("code");
        BigDecimal amount = new BigDecimal(body.get("orderAmount").toString());
        Long userId       = body.get("userId") != null
                ? Long.parseLong(body.get("userId").toString()) : null;

        // brandIds và categoryIds từ giỏ hàng (frontend gửi lên)
        @SuppressWarnings("unchecked")
        java.util.List<Long> brandIds = body.get("brandIds") != null
                ? ((java.util.List<?>) body.get("brandIds")).stream()
                .map(o -> Long.parseLong(o.toString())).toList()
                : null;
        @SuppressWarnings("unchecked")
        java.util.List<Long> categoryIds = body.get("categoryIds") != null
                ? ((java.util.List<?>) body.get("categoryIds")).stream()
                .map(o -> Long.parseLong(o.toString())).toList()
                : null;

        // Lấy thông tin coupon để frontend biết loại (BRAND/CATEGORY) và brandId/categoryId
        Coupon coupon = couponService.findByCode(code);
        BigDecimal discount = couponService.applyCoupon(code, amount, userId, brandIds, categoryIds);
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("discount",    discount);
        result.put("finalAmount", amount.subtract(discount));
        result.put("couponType",  coupon.getCouponType());
        result.put("brandId",     coupon.getBrandId());
        result.put("categoryId",  coupon.getCategoryId());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // POST /coupons — Admin tạo mã
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Coupon>> create(@RequestBody CouponRequest req) {
        Coupon coupon = toEntity(req);
        return ResponseEntity.ok(ApiResponse.success("Tạo mã thành công", couponService.create(coupon)));
    }

    // PUT /coupons/{id} — Admin sửa mã
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Coupon>> update(
            @PathVariable Long id, @RequestBody CouponRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thành công", couponService.update(id, toEntity(req))));
    }

    // DELETE /coupons/{id}
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        couponService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa thành công"));
    }

    // PATCH /coupons/{id}/toggle — Bật/tắt mã
    @PatchMapping("/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> toggle(@PathVariable Long id) {
        Coupon c = couponService.findById(id);
        c.setIsActive(!c.getIsActive());
        couponService.update(id, c);
        return ResponseEntity.ok(ApiResponse.success(c.getIsActive() ? "Đã bật mã" : "Đã tắt mã"));
    }

    private Coupon toEntity(CouponRequest req) {
        Coupon c = new Coupon();
        c.setCode(req.code);
        c.setDescription(req.description);
        c.setDiscountType(req.discountType);
        c.setDiscountValue(req.discountValue);
        c.setMaxDiscount(req.maxDiscount);
        c.setMinOrderAmount(req.minOrderAmount);
        c.setUsageLimit(req.usageLimit);
        c.setStartDate(req.startDate);
        c.setEndDate(req.endDate);
        c.setIsActive(req.isActive != null ? req.isActive : true);
        c.setCouponType(req.couponType != null ? req.couponType : "GENERAL");
        c.setBrandId(req.brandId);
        c.setCategoryId(req.categoryId);
        c.setAutoIssue(req.autoIssue != null ? req.autoIssue : false);
        return c;
    }

    // GET /coupons/my — Tất cả mã còn hiệu lực, lọc mã user đã dùng
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<java.util.List<Coupon>>> getMyCoupons(
            @RequestAttribute(required = false) com.example.demo.module.user.User currentUser) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        return ResponseEntity.ok(ApiResponse.success(couponService.getUsableCoupons(userId)));
    }
}

class CouponRequest {
    public String code;
    public String description;
    public String discountType;
    public BigDecimal discountValue;
    public BigDecimal maxDiscount;
    public BigDecimal minOrderAmount;
    public Integer usageLimit;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    public LocalDateTime startDate;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    public LocalDateTime endDate;
    public Boolean isActive;
    public String  couponType;   // GENERAL, WELCOME, BIRTHDAY, BRAND, CATEGORY
    public Integer brandId;      // Chỉ dùng khi couponType = BRAND
    public Integer categoryId;   // Chỉ dùng khi couponType = CATEGORY
    public Boolean autoIssue;    // Tự động phát (WELCOME, BIRTHDAY)
}