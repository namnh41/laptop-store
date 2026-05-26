package com.example.demo.module.payment.vnpay;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class VNPayConfig {

    @Value("${vnpay.tmn-code}")
    public String tmnCode;

    @Value("${vnpay.hash-secret}")
    public String hashSecret;

    @Value("${vnpay.payment-url}")
    public String paymentUrl;

    @Value("${vnpay.return-url}")
    public String returnUrl;

    @Value("${vnpay.ipn-url}")
    public String ipnUrl;

    public static final String VERSION     = "2.1.0";
    public static final String COMMAND     = "pay";
    public static final String CURRENCY    = "VND";
    public static final String LOCALE      = "vn";
    public static final String ORDER_TYPE  = "other";
}