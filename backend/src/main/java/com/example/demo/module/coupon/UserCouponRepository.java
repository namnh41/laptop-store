package com.example.demo.module.coupon;

import com.example.demo.module.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserCouponRepository extends JpaRepository<UserCoupon, Long> {

    Optional<UserCoupon> findByUserAndCoupon(User user, Coupon coupon);

    List<UserCoupon> findByUserAndIsUsedFalse(User user);

    boolean existsByUserAndCoupon(User user, Coupon coupon);

    boolean existsByUserAndCouponAndIsUsed(User user, Coupon coupon, boolean isUsed);
}