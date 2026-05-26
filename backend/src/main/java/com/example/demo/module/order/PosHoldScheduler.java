package com.example.demo.module.order;

import com.example.demo.module.coupon.CouponService;
import com.example.demo.module.serial.SerialNumberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PosHoldScheduler {

    private final OrderService orderService;
    private final SerialNumberService serialNumberService;
    private final CouponService couponService;

    // Chạy mỗi phút — release draft order hết hạn
    @Scheduled(fixedRate = 60_000)
    public void releaseExpiredHolds() {
        try {
            orderService.releaseExpiredDrafts();
        } catch (Exception e) {
            log.error("Error releasing expired POS holds: {}", e.getMessage());
        }
    }

    // Chạy mỗi phút — release cart hold hết hạn (15 phút không thanh toán)
    @Scheduled(fixedRate = 60_000)
    public void releaseExpiredCartHolds() {
        try {
            serialNumberService.releaseExpiredCartHolds();
        } catch (Exception e) {
            log.error("Error releasing expired cart holds: {}", e.getMessage());
        }
    }

    // Chạy mỗi phút — hủy đơn VNPay hết hạn 15 phút chưa thanh toán
    @Scheduled(fixedRate = 60_000)
    public void releaseExpiredVnpayOrders() {
        try {
            orderService.releaseExpiredVnpayOrders();
        } catch (Exception e) {
            log.error("Error releasing expired VNPay orders: {}", e.getMessage());
        }
    }

    // Chạy mỗi ngày lúc 8:00 sáng — phát mã sinh nhật
    @Scheduled(cron = "0 0 8 * * *")
    public void issueBirthdayCoupons() {
        try {
            couponService.issueBirthdayCoupons();
        } catch (Exception e) {
            log.error("Error issuing birthday coupons: {}", e.getMessage());
        }
    }
}