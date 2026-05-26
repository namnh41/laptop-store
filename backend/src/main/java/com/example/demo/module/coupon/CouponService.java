package com.example.demo.module.coupon;

import com.example.demo.module.order.OrderItem;
import com.example.demo.module.user.User;
import com.example.demo.module.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository    couponRepository;
    private final UserCouponRepository userCouponRepository;
    private final UserRepository      userRepository;

    public Page<Coupon> search(String keyword, Pageable pageable) {
        return couponRepository.search(keyword, pageable);
    }

    public Coupon findByCode(String code) {
        return couponRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Mã không tồn tại: " + code));
    }

    public Coupon findById(Long id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mã giảm giá không tồn tại"));
    }

    // ===== VALIDATE + TÍNH TIỀN GIẢM =====
    // Dùng khi không cần check cart items (POS validate đơn giản)
    public BigDecimal applyCoupon(String code, BigDecimal orderAmount) {
        return applyCoupon(code, orderAmount, null, null, null);
    }

    // Dùng khi có đầy đủ thông tin giỏ hàng (checkout online/POS đầy đủ)
    public BigDecimal applyCoupon(String code, BigDecimal orderAmount,
                                  Long userId, List<Long> brandIds, List<Long> categoryIds) {
        Coupon coupon = couponRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Mã giảm giá không hợp lệ"));

        validateCouponBase(coupon, orderAmount);

        // Kiểm tra mỗi user chỉ dùng mỗi mã 1 lần
        if (userId != null) {
            User user = userRepository.findById(userId).orElse(null);
            if (user != null && userCouponRepository.existsByUserAndCouponAndIsUsed(user, coupon, true)) {
                throw new RuntimeException("Bạn đã sử dụng mã giảm giá này rồi");
            }
        }

        String type = coupon.getCouponType() != null ? coupon.getCouponType() : "GENERAL";

        switch (type) {
            case "WELCOME" -> validateWelcome(coupon, userId);
            case "BIRTHDAY" -> validateBirthday(coupon, userId);
            case "BRAND" -> validateBrand(coupon, brandIds);
            case "CATEGORY" -> validateCategory(coupon, categoryIds);
        }

        return calcDiscount(coupon, orderAmount);
    }

    // ===== PHÁT MÃ TỰ ĐỘNG =====

    // Phát mã chào mừng khi user đăng ký mới
    @Transactional
    public void issueWelcomeCoupon(User user) {
        List<Coupon> welcomeCoupons = couponRepository.findActiveByType("WELCOME");
        for (Coupon c : welcomeCoupons) {
            if (!userCouponRepository.existsByUserAndCoupon(user, c)) {
                UserCoupon uc = new UserCoupon();
                uc.setUser(user);
                uc.setCoupon(c);
                userCouponRepository.save(uc);
            }
        }
    }

    // Phát mã sinh nhật (gọi từ scheduler hàng ngày)
    @Transactional
    public void issueBirthdayCoupons() {
        LocalDate today = LocalDate.now();
        List<User> birthdayUsers = userRepository.findByBirthday(today.getMonthValue(), today.getDayOfMonth());
        List<Coupon> birthdayCoupons = couponRepository.findActiveByType("BIRTHDAY");
        for (User u : birthdayUsers) {
            for (Coupon c : birthdayCoupons) {
                if (!userCouponRepository.existsByUserAndCoupon(u, c)) {
                    UserCoupon uc = new UserCoupon();
                    uc.setUser(u);
                    uc.setCoupon(c);
                    userCouponRepository.save(uc);
                }
            }
        }
    }

    // Lấy tất cả mã còn dùng được, lọc ra những mã user đã dùng rồi
    public List<Coupon> getUsableCoupons(Long userId) {
        List<Coupon> all = couponRepository.findAllUsable(java.time.LocalDateTime.now());
        if (userId == null) return all;
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return all;
        return all.stream()
                .filter(c -> !userCouponRepository.existsByUserAndCouponAndIsUsed(user, c, true))
                .collect(java.util.stream.Collectors.toList());
    }

    @Transactional
    public void incrementUsage(String code) {
        couponRepository.findByCode(code.toUpperCase()).ifPresent(c -> {
            c.setUsedCount(c.getUsedCount() + 1);
            couponRepository.save(c);
        });
    }

    // Ghi nhận user đã dùng mã (tăng usedCount + lưu UserCoupon isUsed=true)
    @Transactional
    public void recordUsage(String code, Long userId) {
        couponRepository.findByCode(code.toUpperCase()).ifPresent(coupon -> {
            coupon.setUsedCount(coupon.getUsedCount() + 1);
            couponRepository.save(coupon);
            if (userId != null) {
                userRepository.findById(userId).ifPresent(user -> {
                    UserCoupon uc = userCouponRepository.findByUserAndCoupon(user, coupon)
                            .orElseGet(() -> {
                                UserCoupon n = new UserCoupon();
                                n.setUser(user);
                                n.setCoupon(coupon);
                                return n;
                            });
                    uc.setIsUsed(true);
                    uc.setUsedAt(java.time.LocalDateTime.now());
                    userCouponRepository.save(uc);
                });
            }
        });
    }

    @Transactional
    public Coupon create(Coupon coupon) {
        coupon.setCode(coupon.getCode().toUpperCase());
        if (couponRepository.existsByCode(coupon.getCode()))
            throw new RuntimeException("Mã '" + coupon.getCode() + "' đã tồn tại");
        if (coupon.getCouponType() == null) coupon.setCouponType("GENERAL");
        return couponRepository.save(coupon);
    }

    @Transactional
    public Coupon update(Long id, Coupon updated) {
        Coupon c = findById(id);
        c.setCode(updated.getCode().toUpperCase());
        c.setDescription(updated.getDescription());
        c.setDiscountType(updated.getDiscountType());
        c.setDiscountValue(updated.getDiscountValue());
        c.setMaxDiscount(updated.getMaxDiscount());
        c.setMinOrderAmount(updated.getMinOrderAmount());
        c.setUsageLimit(updated.getUsageLimit());
        c.setStartDate(updated.getStartDate());
        c.setEndDate(updated.getEndDate());
        c.setIsActive(updated.getIsActive());
        c.setCouponType(updated.getCouponType() != null ? updated.getCouponType() : "GENERAL");
        c.setBrandId(updated.getBrandId());
        c.setCategoryId(updated.getCategoryId());
        c.setAutoIssue(updated.getAutoIssue() != null ? updated.getAutoIssue() : false);
        return couponRepository.save(c);
    }

    @Transactional
    public void delete(Long id) { couponRepository.deleteById(id); }

    // ===== PRIVATE =====

    private void validateCouponBase(Coupon coupon, BigDecimal orderAmount) {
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
                    String.format("%,.0f", coupon.getMinOrderAmount().doubleValue()) + "đ để dùng mã này");
    }

    private void validateWelcome(Coupon coupon, Long userId) {
        if (userId == null) return;
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;
        // Kiểm tra mã đã được phát cho user chưa
        UserCoupon uc = userCouponRepository.findByUserAndCoupon(user, coupon).orElse(null);
        if (uc == null)
            throw new RuntimeException("Mã chào mừng không áp dụng cho tài khoản này");
        if (uc.getIsUsed())
            throw new RuntimeException("Mã chào mừng đã được sử dụng");
    }

    private void validateBirthday(Coupon coupon, Long userId) {
        if (userId == null)
            throw new RuntimeException("Vui lòng đăng nhập để dùng mã sinh nhật");
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;
        // Kiểm tra sinh nhật trong tháng này
        if (user.getDateOfBirth() == null)
            throw new RuntimeException("Tài khoản chưa cập nhật ngày sinh");
        LocalDate today = LocalDate.now();
        if (user.getDateOfBirth().getMonthValue() != today.getMonthValue())
            throw new RuntimeException("Mã sinh nhật chỉ dùng được trong tháng sinh nhật của bạn");
        // Kiểm tra đã dùng chưa
        UserCoupon uc = userCouponRepository.findByUserAndCoupon(user, coupon).orElse(null);
        if (uc != null && uc.getIsUsed())
            throw new RuntimeException("Mã sinh nhật đã được sử dụng");
    }

    private void validateBrand(Coupon coupon, List<Long> brandIds) {
        if (coupon.getBrandId() == null) return;
        if (brandIds == null || brandIds.isEmpty())
            throw new RuntimeException("Mã này chỉ áp dụng cho sản phẩm của thương hiệu cụ thể");
        boolean match = brandIds.stream()
                .anyMatch(id -> id.equals(Long.valueOf(coupon.getBrandId())));
        if (!match)
            throw new RuntimeException("Mã không áp dụng cho thương hiệu trong đơn hàng");
    }

    private void validateCategory(Coupon coupon, List<Long> categoryIds) {
        if (coupon.getCategoryId() == null) return;
        if (categoryIds == null || categoryIds.isEmpty())
            throw new RuntimeException("Mã này chỉ áp dụng cho sản phẩm thuộc danh mục cụ thể");
        boolean match = categoryIds.stream()
                .anyMatch(id -> id.equals(Long.valueOf(coupon.getCategoryId())));
        if (!match)
            throw new RuntimeException("Mã không áp dụng cho danh mục trong đơn hàng");
    }

    private BigDecimal calcDiscount(Coupon coupon, BigDecimal orderAmount) {
        BigDecimal discount;
        if ("PERCENT".equals(coupon.getDiscountType())) {
            discount = orderAmount.multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100));
            if (coupon.getMaxDiscount() != null && discount.compareTo(coupon.getMaxDiscount()) > 0)
                discount = coupon.getMaxDiscount();
        } else {
            discount = coupon.getDiscountValue();
        }
        return discount.min(orderAmount);
    }
}