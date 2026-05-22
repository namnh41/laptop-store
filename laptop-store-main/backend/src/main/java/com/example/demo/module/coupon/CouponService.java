package com.example.demo.module.coupon;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;

    // Validate và tính số tiền giảm
    public BigDecimal applyCoupon(String code, BigDecimal orderAmount) {
        Coupon coupon = couponRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Mã giảm giá không hợp lệ"));

        if (!coupon.getIsActive())
            throw new RuntimeException("Mã giảm giá đã bị vô hiệu hóa");

        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStartDate() != null && now.isBefore(coupon.getStartDate()))
            throw new RuntimeException("Mã giảm giá chưa có hiệu lực");

        if (coupon.getEndDate() != null && now.isAfter(coupon.getEndDate()))
            throw new RuntimeException("Mã giảm giá đã hết hạn");

        if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit())
            throw new RuntimeException("Mã giảm giá đã hết lượt sử dụng");

        if (coupon.getMinOrderAmount() != null && orderAmount.compareTo(coupon.getMinOrderAmount()) < 0)
            throw new RuntimeException("Đơn hàng tối thiểu " +
                    coupon.getMinOrderAmount() + "đ để dùng mã này");

        BigDecimal discount;
        if ("PERCENT".equals(coupon.getDiscountType())) {
            discount = orderAmount.multiply(coupon.getDiscountValue()).divide(BigDecimal.valueOf(100));
            if (coupon.getMaxDiscount() != null && discount.compareTo(coupon.getMaxDiscount()) > 0)
                discount = coupon.getMaxDiscount();
        } else {
            discount = coupon.getDiscountValue();
        }

        // Không giảm hơn tổng đơn hàng
        return discount.min(orderAmount);
    }

    @Transactional
    public void incrementUsage(String code) {
        couponRepository.findByCode(code.toUpperCase()).ifPresent(c -> {
            c.setUsedCount(c.getUsedCount() + 1);
            couponRepository.save(c);
        });
    }

}
//huhu
