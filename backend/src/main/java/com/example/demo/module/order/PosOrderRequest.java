package com.example.demo.module.order;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter @Setter
public class PosOrderRequest {
    private List<PosItem> items;
    private Long customerId;
    private String customerName;
    private String customerPhone;
    private String paymentMethod;
    private String couponCode;
    private String channel = "POS";

    @Getter @Setter
    public static class PosItem {
        private Long variantId;
        private Long serialId;       // serial cụ thể thu ngân chọn
        private String serialNumber; // lưu vào order_item
        private int quantity = 1;
        private int warrantyMonths = 6; // 6=miễn phí, 12=+5%, 24=+10%
    }
}