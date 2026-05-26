package com.example.demo.module.payment.vnpay;

import com.example.demo.common.ApiResponse;
import com.example.demo.module.order.Order;
import com.example.demo.module.order.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import com.example.demo.module.user.User;
import com.example.demo.module.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.net.URI;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/payment/vnpay")
@RequiredArgsConstructor
public class VNPayController {

    private final VNPayService  vnpayService;
    private final OrderService  orderService;
    private final UserRepository userRepository;

    // POST /payment/vnpay/create — Tạo URL thanh toán
    @PostMapping("/create")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, String>>> createPayment(
            @RequestBody Map<String, Object> body,
            HttpServletRequest request) {

        Long   orderId   = Long.parseLong(body.get("orderId").toString());
        Order  order     = orderService.findById(orderId);
        String ipAddress = getClientIp(request);
        String orderInfo = "Thanh toan don hang #" + order.getOrderCode();

        Long userId = order.getUser() != null ? order.getUser().getId() : null;
        String url = vnpayService.createPaymentUrl(
                orderId,
                userId,
                order.getTotal().longValue(),
                orderInfo,
                ipAddress
        );

        return ResponseEntity.ok(ApiResponse.success(Map.of("paymentUrl", url)));
    }

    // GET /payment/vnpay/return — VNPay redirect về sau khi thanh toán
    @GetMapping("/return")
    public ResponseEntity<Void> handleReturn(@RequestParam Map<String, String> params) {
        boolean valid        = vnpayService.verifyReturn(params);
        String  responseCode = params.get("vnp_ResponseCode");
        String  txnRef       = params.get("vnp_TxnRef");
        String  frontendBase = "http://localhost:5173/checkout";

        // Parse orderId và userId từ txnRef (format: orderId_userId_timestamp)
        Long orderId = null;
        Long userId  = null;
        try {
            String[] parts = txnRef.split("_");
            orderId = Long.parseLong(parts[0]);
            userId  = Long.parseLong(parts[1]);
        } catch (Exception ignored) {}

        if (valid && "00".equals(responseCode) && orderId != null) {
            try {
                Order order = orderService.findById(orderId);
                orderService.updatePaymentStatus(orderId, Order.PaymentStatus.PAID, "VNPAY");
                String redirect = frontendBase + "?vnpay=success&orderCode=" + order.getOrderCode();
                return ResponseEntity.status(HttpStatus.FOUND)
                        .location(URI.create(redirect)).build();
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.FOUND)
                        .location(URI.create(frontendBase + "?vnpay=error")).build();
            }
        }
        // Hủy đơn và khôi phục giỏ hàng khi fail/cancel
        try {
            User user = userId != null ? userRepository.findById(userId).orElse(null) : null;
            if (orderId != null) orderService.cancelVnpayOrder(orderId, user);
        } catch (Exception ignored) {}

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(frontendBase + "?vnpay=fail")).build();
    }

    private User getCurrentUser() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) return null;
            String email = auth.getName();
            return userRepository.findByEmail(email).orElse(null);
        } catch (Exception e) { return null; }
    }

    // POST /payment/vnpay/ipn — VNPay server-to-server notify
    @PostMapping("/ipn")
    public ResponseEntity<String> handleIpn(@RequestParam Map<String, String> params) {
        boolean valid       = vnpayService.verifyReturn(params);
        String  responseCode = params.get("vnp_ResponseCode");

        if (valid && "00".equals(responseCode)) {
            try {
                String txnRef = params.get("vnp_TxnRef");
                Long orderId  = Long.parseLong(txnRef.split("_")[0]);
                orderService.updatePaymentStatus(orderId, Order.PaymentStatus.PAID, "VNPAY");
            } catch (Exception ignored) {}
            return ResponseEntity.ok("{\"RspCode\":\"00\",\"Message\":\"Confirm Success\"}");
        }
        return ResponseEntity.ok("{\"RspCode\":\"97\",\"Message\":\"Fail\"}");
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) ip = request.getRemoteAddr();
        return ip.split(",")[0].trim();
    }
}