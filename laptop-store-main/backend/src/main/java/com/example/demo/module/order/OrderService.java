package com.example.demo.module.order;

import com.example.demo.module.cart.Cart;
import com.example.demo.module.cart.CartService;
import com.example.demo.module.coupon.CouponService;
import com.example.demo.module.product.Laptop;
import com.example.demo.module.product.LaptopVariant;
import com.example.demo.module.product.ProductService;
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
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductService productService;
    private final CouponService couponService;
    private final UserRepository userRepository;

    private final AtomicLong orderCounter = new AtomicLong(0);

    // ==================== TẠO ĐƠN HÀNG ====================

    @Transactional
    public Order createFromCart(Cart cart, User user,
                                String recipientName, String recipientPhone,
                                String shippingAddress,
                                Order.PaymentMethod paymentMethod, String note) {

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Giỏ hàng đang trống");
        }

        // Tính tiền & tạo order items
        List<OrderItem> orderItems = cart.getItems().stream().map(cartItem -> {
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

            OrderItem item = new OrderItem();
            item.setVariant(variant);
            item.setLaptopName(laptop.getName());
            item.setVariantInfo(variantInfo);
            item.setUnitPrice(price);
            item.setQuantity(qty);
            item.setSubtotal(price.multiply(BigDecimal.valueOf(qty)));
            return item;
        }).collect(Collectors.toList());

        // Tính tổng tiền
        BigDecimal subtotal = orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal shippingFee = BigDecimal.ZERO; // Tạm thời miễn phí vận chuyển
        BigDecimal total = subtotal.add(shippingFee);

        // Tạo đơn hàng
        Order order = new Order();
        order.setUser(user);
        order.setOrderCode(generateOrderCode());
        order.setRecipientName(recipientName);
        order.setRecipientPhone(recipientPhone);
        order.setShippingAddress(shippingAddress);
        order.setSubtotal(subtotal);
        order.setShippingFee(shippingFee);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setTotal(total);
        order.setPaymentMethod(paymentMethod);
        order.setNote(note);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setPaymentStatus(Order.PaymentStatus.UNPAID);

        // Link order items → order
        orderItems.forEach(item -> item.setOrder(order));
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);

        // Trừ tồn kho
        cart.getItems().forEach(cartItem ->
                productService.decreaseStock(cartItem.getVariant().getId(), cartItem.getQuantity())
        );

        // Xóa giỏ hàng sau khi đặt hàng
        cartService.clearCart(cart);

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

    public Page<Order> getOrdersByStatus(Order.OrderStatus status, Pageable pageable) {
        return orderRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
    }

    public Page<Order> searchOrders(Order.OrderStatus status, String keyword, Pageable pageable) {
        return orderRepository.searchOrders(status, keyword, pageable);
    }

    public Map<String, Long> countByStatus() {
        Map<String, Long> result = new HashMap<>();
        for (Order.OrderStatus s : Order.OrderStatus.values()) {
            result.put(s.name(), orderRepository.countByStatus(s));
        }
        return result;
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
    @Transactional
    public Order createPosOrder(PosOrderRequest request, User staff) {

        List<OrderItem> orderItems = request.getItems().stream().map(reqItem -> {
            LaptopVariant variant = productService.findVariantById(reqItem.getVariantId());
            Laptop laptop = variant.getLaptop();

            if (variant.getStock() < reqItem.getQuantity())
                throw new RuntimeException("Sản phẩm '" + laptop.getName() + "' không đủ hàng");

            String variantInfo = variant.getOptionValues().stream()
                    .map(ov -> ov.getValue())
                    .collect(Collectors.joining(" / "));

            BigDecimal price = variant.getSalePrice() != null ? variant.getSalePrice() : variant.getPrice();

            OrderItem item = new OrderItem();
            item.setVariant(variant);
            item.setLaptopName(laptop.getName());
            item.setVariantInfo(variantInfo);
            item.setUnitPrice(price);
            item.setQuantity(reqItem.getQuantity());
            item.setSubtotal(price.multiply(BigDecimal.valueOf(reqItem.getQuantity())));
            return item;
        }).collect(Collectors.toList());

        BigDecimal subtotal = orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Áp mã giảm giá nếu có
        BigDecimal discount = BigDecimal.ZERO;
        String couponCode = null;
        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            discount   = couponService.applyCoupon(request.getCouponCode(), subtotal);
            couponCode = request.getCouponCode().toUpperCase();
            couponService.incrementUsage(couponCode);
        }

        // Tìm user nếu có customerId
        User customer = null;
        if (request.getCustomerId() != null) {
            customer = userRepository.findById(request.getCustomerId()).orElse(null);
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
        order.setStatus(Order.OrderStatus.DELIVERED); // POS = giao hàng ngay
        order.setPaymentStatus(Order.PaymentStatus.PAID);
        order.setCouponCode(couponCode);
        order.setStaff(staff);
        order.setNote("Bán tại quầy");

        orderItems.forEach(item -> item.setOrder(order));
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);

        // Trừ tồn kho
        request.getItems().forEach(reqItem ->
                productService.decreaseStock(reqItem.getVariantId(), reqItem.getQuantity())
        );

        return savedOrder;
    }

}