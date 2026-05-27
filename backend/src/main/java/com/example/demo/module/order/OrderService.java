package com.example.demo.module.order;

import com.example.demo.module.cart.Cart;
import com.example.demo.module.cart.CartService;
import com.example.demo.module.coupon.CouponService;
import com.example.demo.module.product.ProductService;
import com.example.demo.module.serial.SerialNumber;
import com.example.demo.module.serial.SerialNumberService;
import com.example.demo.module.user.User;
import com.example.demo.module.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Optional;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import jakarta.annotation.PostConstruct;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductService productService;
    private final CouponService couponService;
    private final SerialNumberService serialNumberService;
    private final UserRepository userRepository;

    private final AtomicLong orderCounter = new AtomicLong(0);

    @PostConstruct
    public void initOrderCounter() {
        // Đọc số thứ tự lớn nhất trong ngày từ DB để tránh trùng sau restart
        String today = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "ORD-" + today + "-%";
        try {
            String maxCode = orderRepository.findMaxOrderCodeByPrefix(prefix);
            if (maxCode != null) {
                // Parse số cuối: "ORD-20260401-0005" → 5
                String[] parts = maxCode.split("-");
                long seq = Long.parseLong(parts[parts.length - 1]);
                orderCounter.set(seq);
            }
        } catch (Exception e) {
            // Giữ nguyên 0 nếu lỗi
        }
    }

    // ==================== TẠO ĐƠN HÀNG ====================

    private BigDecimal calcWarrantyFee(BigDecimal unitPrice, int quantity, int warrantyMonths) {
        if (warrantyMonths == 12) return unitPrice.multiply(BigDecimal.valueOf(quantity)).multiply(new BigDecimal("0.05"));
        if (warrantyMonths == 24) return unitPrice.multiply(BigDecimal.valueOf(quantity)).multiply(new BigDecimal("0.10"));
        return BigDecimal.ZERO;
    }

    @Transactional
    public Order createFromCart(Cart cart, User user,
                                String recipientName, String recipientPhone,
                                String shippingAddress,
                                Order.PaymentMethod paymentMethod, String note,
                                List<Long> variantIds, String couponCode,
                                String shippingMethod,
                                java.util.Map<Long, Integer> warrantyMap) {

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Giỏ hàng đang trống");
        }

        // Lọc các item được chọn (null = tất cả)
        List<com.example.demo.module.cart.CartItem> selectedItems =
                (variantIds != null && !variantIds.isEmpty())
                        ? cart.getItems().stream()
                                .filter(ci -> variantIds.contains(ci.getVariant().getId()))
                                .collect(Collectors.toList())
                        : new java.util.ArrayList<>(cart.getItems());

        if (selectedItems.isEmpty()) {
            throw new RuntimeException("Không có sản phẩm nào được chọn");
        }

        // Tính tiền & tạo order items
        List<OrderItem> orderItems = selectedItems.stream().map(cartItem -> {
            var variant  = cartItem.getVariant();
            var laptop   = variant.getLaptop();
            var price    = variant.getCurrentPrice();
            var qty      = cartItem.getQuantity();

            // Kiểm tra tồn kho
            if (variant.getStock() < qty) {
                throw new RuntimeException("Sản phẩm '" + laptop.getName() + "' không đủ hàng");
            }

            // Tạo chuỗi mô tả variant: "i7 / 16GB / 512GB / Silver"
            String variantInfo = variant.getOptionValues().stream()
                    .map(ov -> ov.getValue())
                    .collect(Collectors.joining(" / "));

            int wMonths = (warrantyMap != null && warrantyMap.containsKey(variant.getId()))
                    ? warrantyMap.get(variant.getId()) : 6;
            BigDecimal wFee = calcWarrantyFee(price, qty, wMonths);

            OrderItem item = new OrderItem();
            item.setVariant(variant);
            item.setLaptopName(laptop.getName());
            item.setVariantInfo(variantInfo);
            item.setUnitPrice(price);
            item.setQuantity(qty);
            item.setSubtotal(price.multiply(BigDecimal.valueOf(qty)).add(wFee));
            item.setWarrantyMonths(wMonths);
            item.setWarrantyFee(wFee);
            return item;
        }).collect(Collectors.toList());

        // Tính tổng tiền
        BigDecimal subtotal = orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String resolvedShipping = (shippingMethod != null && shippingMethod.equals("EXPRESS")) ? "EXPRESS" : "STANDARD";
        BigDecimal shippingFee = resolvedShipping.equals("EXPRESS")
                ? BigDecimal.valueOf(100_000) : BigDecimal.valueOf(50_000);

        // Áp mã giảm giá
        BigDecimal discount = BigDecimal.ZERO;
        String appliedCoupon = null;
        if (couponCode != null && !couponCode.isBlank()) {
            Long userId = user != null ? user.getId() : null;
            discount = couponService.applyCoupon(couponCode, subtotal, userId,
                    extractBrandIds(orderItems), extractCategoryIds(orderItems));
            appliedCoupon = couponCode.toUpperCase();
        }

        BigDecimal total = subtotal.add(shippingFee).subtract(discount).max(BigDecimal.ZERO);

        // Tạo đơn hàng
        Order order = new Order();
        order.setUser(user);
        order.setOrderCode(generateOrderCode());
        order.setRecipientName(recipientName);
        order.setRecipientPhone(recipientPhone);
        order.setShippingAddress(shippingAddress);
        order.setSubtotal(subtotal);
        order.setShippingFee(shippingFee);
        order.setDiscountAmount(discount);
        order.setTotal(total);
        order.setCouponCode(appliedCoupon);
        order.setPaymentMethod(paymentMethod);
        order.setNote(note);
        order.setShippingMethod(resolvedShipping);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setPaymentStatus(
                paymentMethod == Order.PaymentMethod.COD
                        ? Order.PaymentStatus.PAID
                        : Order.PaymentStatus.UNPAID
        );

        // Link order items → order
        orderItems.forEach(item -> item.setOrder(order));
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);

        if (appliedCoupon != null) {
            couponService.recordUsage(appliedCoupon, user != null ? user.getId() : null);
        }

        // Trừ tồn kho và xóa khỏi giỏ hàng (chỉ các item được đặt)
        selectedItems.forEach(cartItem -> {
            productService.decreaseStock(cartItem.getVariant().getId(), cartItem.getQuantity());
            cartService.removeItem(cart, cartItem.getVariant().getId());
        });

        return savedOrder;
    }

    // ==================== XEM ĐƠN HÀNG ====================

    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại: " + id));
    }

    public Order findByOrderCode(String orderCode) {
        return orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại: " + orderCode));
    }

    public Page<Order> getOrdersByUser(Long userId, Pageable pageable) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    public Page<Order> getOrdersByUserAndStatus(Long userId, Order.OrderStatus status, Pageable pageable) {
        return orderRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, status, pageable);
    }

    public Page<Order> getOrdersByStatus(Order.OrderStatus status, Pageable pageable) {
        return orderRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
    }

    public Page<Order> searchOrders(Order.OrderStatus status, String channel, String shippingMethod, String keyword, Pageable pageable) {
        return orderRepository.searchOrders(status, channel, shippingMethod, keyword, pageable);
    }

    public Map<String, Long> countByStatus() {
        Map<String, Long> result = new HashMap<>();
        for (Order.OrderStatus s : Order.OrderStatus.values()) {
            result.put(s.name(), orderRepository.countByStatus(s));
        }
        return result;
    }

    public Map<String, Object> dashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        long total = 0;
        for (Order.OrderStatus s : Order.OrderStatus.values()) {
            long count = orderRepository.countByStatus(s);
            stats.put(s.name(), count);
            total += count;
        }
        stats.put("TOTAL", total);
        stats.put("REVENUE", orderRepository.sumTotalRevenue());
        return stats;
    }

    // ==================== CẬP NHẬT TRẠNG THÁI (STAFF/ADMIN) ====================

    @Transactional
    public Order updateStatus(Long orderId, Order.OrderStatus newStatus, User staff) {
        Order order = findById(orderId);
        validateStatusTransition(order.getStatus(), newStatus);
        order.setStatus(newStatus);
        order.setStaff(staff);
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(Long orderId, String reason, User cancelledBy) {
        Order order = findById(orderId);

        if (order.getStatus() != Order.OrderStatus.PENDING &&
                order.getStatus() != Order.OrderStatus.CONFIRMED) {
            throw new RuntimeException("Không thể huỷ đơn hàng ở trạng thái: " + order.getStatus());
        }

        // Hoàn lại tồn kho
        order.getItems().forEach(item ->
                productService.updateVariantStock(
                        item.getVariant().getId(),
                        item.getVariant().getStock() + item.getQuantity()
                )
        );

        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setCancelledReason(reason);
        order.setStaff(cancelledBy);
        return orderRepository.save(order);
    }

    // ==================== PRIVATE ====================

    private String generateOrderCode() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long seq = orderCounter.incrementAndGet();
        return String.format("ORD-%s-%04d", date, seq);
    }



    // ==================== POS HOLD (HÓA ĐƠN CHỜ) ====================

    @Transactional
    public Order createDraft(PosOrderRequest request, User staff, int holdMinutes) {
        // Validate SĐT bắt buộc
        if (request.getCustomerPhone() == null || request.getCustomerPhone().isBlank()) {
            throw new RuntimeException("Vui lòng nhập số điện thoại khách hàng");
        }

        List<OrderItem> orderItems = request.getItems().stream().map(reqItem -> {
            var variant = productService.findVariantById(reqItem.getVariantId());
            var laptop  = variant.getLaptop();

            SerialNumber serial = serialNumberService.findById(reqItem.getSerialId());
            if (serial.getStatus() != SerialNumber.Status.AVAILABLE || serial.getHoldId() != null) {
                throw new RuntimeException("Serial " + serial.getSerialNumber() + " không còn khả dụng");
            }

            String variantInfo = variant.getOptionValues().stream()
                    .map(ov -> ov.getValue())
                    .collect(Collectors.joining(" / "));

            BigDecimal price = variant.getSalePrice() != null ? variant.getSalePrice() : variant.getPrice();
            int wMonths = reqItem.getWarrantyMonths();
            BigDecimal wFee = calcWarrantyFee(price, 1, wMonths);

            OrderItem item = new OrderItem();
            item.setVariant(variant);
            item.setLaptopName(laptop.getName());
            item.setVariantInfo(variantInfo);
            item.setUnitPrice(price);
            item.setQuantity(1);
            item.setSubtotal(price.add(wFee));
            item.setSerialNumber(serial.getSerialNumber());
            item.setWarrantyMonths(wMonths);
            item.setWarrantyFee(wFee);
            return item;
        }).collect(Collectors.toList());

        BigDecimal subtotal = orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal discount = BigDecimal.ZERO;
        String couponCode   = null;
        User customer = null;
        if (request.getCustomerId() != null) {
            customer = userRepository.findById(request.getCustomerId()).orElse(null);
        }
        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            Long userId = customer != null ? customer.getId() : null;
            discount   = couponService.applyCoupon(request.getCouponCode(), subtotal,
                    userId, extractBrandIds(orderItems), extractCategoryIds(orderItems));
            couponCode = request.getCouponCode().toUpperCase();
        }

        Order order = new Order();
        order.setUser(customer);
        order.setOrderCode(generateOrderCode());
        order.setRecipientName(request.getCustomerName() != null ? request.getCustomerName() : "Khách vãng lai");
        order.setRecipientPhone(request.getCustomerPhone());
        order.setShippingAddress("Mua tại quầy");
        order.setSubtotal(subtotal);
        order.setShippingFee(BigDecimal.ZERO);
        order.setDiscountAmount(discount);
        order.setTotal(subtotal.subtract(discount).max(BigDecimal.ZERO));
        order.setPaymentMethod(Order.PaymentMethod.valueOf(
                request.getPaymentMethod() != null ? request.getPaymentMethod() : "CASH"));
        order.setStatus(Order.OrderStatus.DRAFT);
        order.setPaymentStatus(Order.PaymentStatus.UNPAID);
        order.setCouponCode(couponCode);
        order.setStaff(staff);
        order.setNote("Hóa đơn chờ - Bán tại quầy");
        order.setChannel("POS");
        order.setExpiresAt(LocalDateTime.now().plusMinutes(holdMinutes));

        orderItems.forEach(item -> item.setOrder(order));
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);

        // Lock serial
        request.getItems().forEach(reqItem ->
                serialNumberService.holdSerial(reqItem.getSerialId(), savedOrder.getId())
        );

        return savedOrder;
    }

    // Hoàn tất thanh toán hóa đơn chờ
    @Transactional
    public Order checkoutDraft(Long orderId, String paymentMethod, User staff) {
        Order order = findById(orderId);

        if (order.getStatus() != Order.OrderStatus.DRAFT) {
            throw new RuntimeException("Hóa đơn không ở trạng thái chờ");
        }
        if (order.getExpiresAt() != null && LocalDateTime.now().isAfter(order.getExpiresAt())) {
            // Hết hạn → tự release
            expireDraft(order);
            throw new RuntimeException("Hóa đơn đã hết thời gian giữ chỗ");
        }

        if (paymentMethod != null) {
            order.setPaymentMethod(Order.PaymentMethod.valueOf(paymentMethod));
        }
        order.setStatus(Order.OrderStatus.DELIVERED);
        order.setPaymentStatus(Order.PaymentStatus.PAID);
        order.setExpiresAt(null);
        order.setStaff(staff);
        order.setNote("Bán tại quầy");

        Order savedOrder = orderRepository.save(order);

        // Đánh dấu serial đã bán + release hold
        savedOrder.getItems().forEach(item ->
                serialNumberService.markSoldBySerialNumber(item.getSerialNumber())
        );

        // Reload để lấy items đầy đủ
        return orderRepository.findById(savedOrder.getId())
                .orElse(savedOrder);
    }

    // Huỷ hóa đơn chờ
    @Transactional
    public void cancelDraft(Long orderId) {
        Order order = findById(orderId);
        if (order.getStatus() != Order.OrderStatus.DRAFT) {
            throw new RuntimeException("Chỉ có thể hủy hóa đơn ở trạng thái chờ");
        }
        expireDraft(order);
        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);
    }

    // Lấy danh sách hóa đơn chờ đang active
    public List<Order> getActiveDrafts() {
        return orderRepository.findActiveDrafts(Order.OrderStatus.DRAFT, LocalDateTime.now());
    }

    // Job release expired drafts (gọi từ scheduler)
    @Transactional
    public void releaseExpiredDrafts() {
        List<Order> expired = orderRepository.findExpiredDrafts(Order.OrderStatus.DRAFT, LocalDateTime.now());
        expired.forEach(order -> {
            expireDraft(order);
            order.setStatus(Order.OrderStatus.EXPIRED);
            orderRepository.save(order);
        });
    }


    private List<Long> extractBrandIds(List<OrderItem> items) {
        return items.stream()
                .filter(i -> i.getVariant() != null && i.getVariant().getLaptop() != null
                        && i.getVariant().getLaptop().getBrand() != null)
                .map(i -> i.getVariant().getLaptop().getBrand().getId().longValue())
                .distinct().toList();
    }

    private List<Long> extractCategoryIds(List<OrderItem> items) {
        return items.stream()
                .filter(i -> i.getVariant() != null && i.getVariant().getLaptop() != null
                        && i.getVariant().getLaptop().getCategory() != null)
                .map(i -> i.getVariant().getLaptop().getCategory().getId().longValue())
                .distinct().toList();
    }

    private void expireDraft(Order order) {
        // Release tất cả serial của order này
        order.getItems().forEach(item ->
                serialNumberService.releaseHoldBySerialNumber(item.getSerialNumber())
        );
    }


    // ==================== POS ORDER ====================

    @Transactional
    public Order createPosOrder(PosOrderRequest request, User staff) {

        List<OrderItem> orderItems = request.getItems().stream().map(reqItem -> {
            var variant = productService.findVariantById(reqItem.getVariantId());
            var laptop  = variant.getLaptop();

            // Kiểm tra serial được chỉ định
            SerialNumber serial = serialNumberService.findById(reqItem.getSerialId());
            if (serial.getStatus() != SerialNumber.Status.AVAILABLE) {
                throw new RuntimeException("Serial " + serial.getSerialNumber() + " không còn khả dụng");
            }

            String variantInfo = variant.getOptionValues().stream()
                    .map(ov -> ov.getValue())
                    .collect(Collectors.joining(" / "));

            BigDecimal price = variant.getSalePrice() != null ? variant.getSalePrice() : variant.getPrice();
            int wMonths = reqItem.getWarrantyMonths();
            BigDecimal wFee = calcWarrantyFee(price, 1, wMonths);

            OrderItem item = new OrderItem();
            item.setVariant(variant);
            item.setLaptopName(laptop.getName());
            item.setVariantInfo(variantInfo);
            item.setUnitPrice(price);
            item.setQuantity(1);
            item.setSubtotal(price.add(wFee));
            item.setSerialNumber(serial.getSerialNumber());
            item.setWarrantyMonths(wMonths);
            item.setWarrantyFee(wFee);
            return item;
        }).collect(Collectors.toList());

        BigDecimal subtotal = orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Áp mã giảm giá (kèm validate brand/category)
        BigDecimal discount  = BigDecimal.ZERO;
        String couponCode    = null;
        User customer = null;
        if (request.getCustomerId() != null) {
            customer = userRepository.findById(request.getCustomerId()).orElse(null);
        }
        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            Long userId = customer != null ? customer.getId() : null;
            discount   = couponService.applyCoupon(request.getCouponCode(), subtotal,
                    userId, extractBrandIds(orderItems), extractCategoryIds(orderItems));
            couponCode = request.getCouponCode().toUpperCase();
            couponService.incrementUsage(couponCode);
        }

        Order order = new Order();
        order.setUser(customer);
        order.setOrderCode(generateOrderCode());
        order.setRecipientName(request.getCustomerName() != null ? request.getCustomerName() : "Khách vãng lai");
        order.setRecipientPhone(request.getCustomerPhone() != null ? request.getCustomerPhone() : "");
        order.setShippingAddress("Mua tại quầy");
        order.setSubtotal(subtotal);
        order.setShippingFee(BigDecimal.ZERO);
        order.setDiscountAmount(discount);
        order.setTotal(subtotal.subtract(discount).max(BigDecimal.ZERO));
        order.setPaymentMethod(Order.PaymentMethod.valueOf(request.getPaymentMethod()));
        order.setStatus(Order.OrderStatus.DELIVERED);
        order.setPaymentStatus(Order.PaymentStatus.PAID);
        order.setCouponCode(couponCode);
        order.setStaff(staff);
        order.setNote("Bán tại quầy");
        order.setChannel("POS");

        orderItems.forEach(item -> item.setOrder(order));
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);

        // Đánh dấu serial đã bán
        request.getItems().forEach(reqItem ->
                serialNumberService.markSold(reqItem.getSerialId())
        );

        return savedOrder;
    }

    // ==================== MUA NGAY (không qua giỏ hàng) ====================

    @Transactional
    public Order createBuyNow(Long variantId, int quantity, User user,
                               String recipientName, String recipientPhone,
                               String shippingAddress, Order.PaymentMethod paymentMethod, String note,
                               String couponCode, String shippingMethod, Integer warrantyMonths) {

        var variant = productService.findVariantById(variantId);
        var laptop  = variant.getLaptop();

        if (variant.getStock() < quantity) {
            throw new RuntimeException("Sản phẩm '" + laptop.getName() + "' không đủ hàng");
        }

        String variantInfo = variant.getOptionValues().stream()
                .map(ov -> ov.getValue())
                .collect(Collectors.joining(" / "));

        BigDecimal price = variant.getCurrentPrice();
        int wMonths = (warrantyMonths != null && (warrantyMonths == 12 || warrantyMonths == 24)) ? warrantyMonths : 6;
        BigDecimal wFee = calcWarrantyFee(price, quantity, wMonths);

        OrderItem item = new OrderItem();
        item.setVariant(variant);
        item.setLaptopName(laptop.getName());
        item.setVariantInfo(variantInfo);
        item.setUnitPrice(price);
        item.setQuantity(quantity);
        item.setSubtotal(price.multiply(BigDecimal.valueOf(quantity)).add(wFee));
        item.setWarrantyMonths(wMonths);
        item.setWarrantyFee(wFee);

        BigDecimal subtotal = item.getSubtotal();
        String resolvedShipping = (shippingMethod != null && shippingMethod.equals("EXPRESS")) ? "EXPRESS" : "STANDARD";
        BigDecimal shippingFee = resolvedShipping.equals("EXPRESS")
                ? BigDecimal.valueOf(100_000) : BigDecimal.valueOf(50_000);

        // Áp mã giảm giá
        List<OrderItem> singleItemList = new java.util.ArrayList<>();
        singleItemList.add(item);
        BigDecimal discount = BigDecimal.ZERO;
        String appliedCoupon = null;
        if (couponCode != null && !couponCode.isBlank()) {
            Long userId = user != null ? user.getId() : null;
            discount = couponService.applyCoupon(couponCode, subtotal, userId,
                    extractBrandIds(singleItemList), extractCategoryIds(singleItemList));
            appliedCoupon = couponCode.toUpperCase();
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderCode(generateOrderCode());
        order.setRecipientName(recipientName);
        order.setRecipientPhone(recipientPhone);
        order.setShippingAddress(shippingAddress);
        order.setSubtotal(subtotal);
        order.setShippingFee(shippingFee);
        order.setDiscountAmount(discount);
        order.setTotal(subtotal.add(shippingFee).subtract(discount).max(BigDecimal.ZERO));
        order.setCouponCode(appliedCoupon);
        order.setPaymentMethod(paymentMethod);
        order.setNote(note);
        order.setShippingMethod(resolvedShipping);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setPaymentStatus(
                paymentMethod == Order.PaymentMethod.COD
                        ? Order.PaymentStatus.PAID
                        : Order.PaymentStatus.UNPAID
        );

        item.setOrder(order);
        order.setItems(singleItemList);

        Order savedOrder = orderRepository.save(order);

        if (appliedCoupon != null) {
            couponService.recordUsage(appliedCoupon, user != null ? user.getId() : null);
        }

        productService.decreaseStock(variantId, quantity);

        return savedOrder;
    }

    // ==================== VNPAY PENDING ====================

    // Lấy đơn VNPay chưa thanh toán của user (trả về đơn mới nhất)
    public Optional<Order> getPendingVnpayOrder(Long userId) {
        List<Order> orders = orderRepository.findPendingVnpayByUserId(
                userId, Order.PaymentMethod.VNPAY, Order.PaymentStatus.UNPAID, Order.OrderStatus.PENDING
        );
        return orders.isEmpty() ? Optional.empty() : Optional.of(orders.get(0));
    }

    // Hủy đơn VNPay chưa thanh toán và trả sản phẩm về giỏ hàng
    @Transactional
    public void cancelVnpayOrder(Long orderId, User user) {
        Order order = findById(orderId);

        // Nếu đơn đã không còn PENDING/UNPAID, bỏ qua (tránh double-cancel)
        if (order.getStatus() != Order.OrderStatus.PENDING ||
                order.getPaymentStatus() != Order.PaymentStatus.UNPAID) {
            return;
        }

        // Hoàn lại tồn kho
        order.getItems().forEach(item ->
                productService.updateVariantStock(
                        item.getVariant().getId(),
                        item.getVariant().getStock() + item.getQuantity()
                )
        );

        // Trả sản phẩm về giỏ hàng nếu có user đăng nhập
        if (user != null) {
            Cart cart = cartService.getOrCreateCartForUser(user);
            order.getItems().forEach(item -> {
                try {
                    cartService.addItem(cart, item.getVariant().getId(), item.getQuantity());
                } catch (Exception ignored) {
                    // Bỏ qua nếu không thêm được vào giỏ
                }
            });
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setCancelledReason("Hủy đơn VNPay chưa thanh toán");
        orderRepository.save(order);
    }

    // Hủy tự động các đơn VNPay quá 15 phút chưa thanh toán (gọi từ scheduler)
    @Transactional
    public void releaseExpiredVnpayOrders() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(15);
        List<Order> expired = orderRepository.findExpiredPendingVnpayOrders(
                Order.PaymentMethod.VNPAY, Order.PaymentStatus.UNPAID, Order.OrderStatus.PENDING, cutoffTime
        );
        expired.forEach(order -> {
            // Hoàn lại tồn kho
            order.getItems().forEach(item ->
                    productService.updateVariantStock(
                            item.getVariant().getId(),
                            item.getVariant().getStock() + item.getQuantity()
                    )
            );

            // Trả về giỏ hàng nếu có user
            if (order.getUser() != null) {
                Cart cart = cartService.getOrCreateCartForUser(order.getUser());
                order.getItems().forEach(item -> {
                    try {
                        cartService.addItem(cart, item.getVariant().getId(), item.getQuantity());
                    } catch (Exception ignored) {}
                });
            }

            order.setStatus(Order.OrderStatus.CANCELLED);
            order.setCancelledReason("Tự động hủy sau 15 phút không thanh toán VNPay");
            orderRepository.save(order);
        });
    }

    @Transactional
    public void updatePaymentStatus(Long orderId, Order.PaymentStatus status, String method) {
        Order order = findById(orderId);
        order.setPaymentStatus(status);
        if (method != null) order.setPaymentMethod(Order.PaymentMethod.valueOf(method));
        if (status == Order.PaymentStatus.PAID && order.getStatus() == Order.OrderStatus.PENDING) {
            order.setStatus(Order.OrderStatus.CONFIRMED);
        }
        orderRepository.save(order);
    }

    private void validateStatusTransition(Order.OrderStatus current, Order.OrderStatus next) {
        boolean valid = switch (current) {
            case PENDING   -> next == Order.OrderStatus.CONFIRMED  || next == Order.OrderStatus.CANCELLED;
            case CONFIRMED -> next == Order.OrderStatus.SHIPPING   || next == Order.OrderStatus.CANCELLED;
            case SHIPPING  -> next == Order.OrderStatus.DELIVERED  || next == Order.OrderStatus.RETURNED;
            default        -> false;
        };
        if (!valid) {
            throw new RuntimeException(
                    "Không thể chuyển trạng thái từ " + current + " sang " + next
            );
        }
    }
}