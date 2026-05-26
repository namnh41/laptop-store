package com.example.demo.module.payment.vnpay;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@RequiredArgsConstructor
public class VNPayService {

    private final VNPayConfig config;

    // Tạo URL thanh toán VNPay
    public String createPaymentUrl(Long orderId, Long userId, long amount, String orderInfo, String ipAddress) {
        Map<String, String> params = new TreeMap<>();
        params.put("vnp_Version",    VNPayConfig.VERSION);
        params.put("vnp_Command",    VNPayConfig.COMMAND);
        params.put("vnp_TmnCode",    config.tmnCode);
        params.put("vnp_Amount",     String.valueOf(amount * 100)); // VNPay nhân 100
        params.put("vnp_CurrCode",   VNPayConfig.CURRENCY);
        params.put("vnp_TxnRef",     orderId + "_" + (userId != null ? userId : 0) + "_" + System.currentTimeMillis());
        params.put("vnp_OrderInfo",  orderInfo);
        params.put("vnp_OrderType",  VNPayConfig.ORDER_TYPE);
        params.put("vnp_Locale",     VNPayConfig.LOCALE);
        params.put("vnp_ReturnUrl",  config.returnUrl);
        params.put("vnp_IpAddr",     ipAddress);
        params.put("vnp_CreateDate", new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()));

        // Build query string
        StringBuilder query = new StringBuilder();
        StringBuilder hashData = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            String encodedKey   = URLEncoder.encode(entry.getKey(),   StandardCharsets.US_ASCII);
            String encodedValue = URLEncoder.encode(entry.getValue(), StandardCharsets.US_ASCII);
            query.append(encodedKey).append('=').append(encodedValue).append('&');
            hashData.append(encodedKey).append('=').append(encodedValue).append('&');
        }
        query.deleteCharAt(query.length() - 1);
        hashData.deleteCharAt(hashData.length() - 1);

        String secureHash = hmacSHA512(config.hashSecret, hashData.toString());
        return config.paymentUrl + "?" + query + "&vnp_SecureHash=" + secureHash;
    }

    // Xác thực callback từ VNPay
    public boolean verifyReturn(Map<String, String> params) {
        String receivedHash = params.get("vnp_SecureHash");
        if (receivedHash == null) return false;

        Map<String, String> filtered = new TreeMap<>(params);
        filtered.remove("vnp_SecureHash");
        filtered.remove("vnp_SecureHashType");

        StringBuilder hashData = new StringBuilder();
        for (Map.Entry<String, String> entry : filtered.entrySet()) {
            hashData.append(URLEncoder.encode(entry.getKey(),   StandardCharsets.US_ASCII))
                    .append('=')
                    .append(URLEncoder.encode(entry.getValue(), StandardCharsets.US_ASCII))
                    .append('&');
        }
        hashData.deleteCharAt(hashData.length() - 1);

        String expectedHash = hmacSHA512(config.hashSecret, hashData.toString());
        return expectedHash.equalsIgnoreCase(receivedHash);
    }

    private String hmacSHA512(String key, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] bytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("HMAC error", e);
        }
    }
}