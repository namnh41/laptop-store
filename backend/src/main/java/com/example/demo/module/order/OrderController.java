package com.example.demo.module.order;

import com.example.demo.common.ApiResponse;
import com.example.demo.module.cart.Cart;
import com.example.demo.module.cart.CartService;
import com.example.demo.module.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;

    // POST /orders  (đặt hàng từ giỏ hàng)
    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @RequestAttribute(required = false) User currentUser,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @Valid @RequestBody CreateOrderRequest request) {

        Cart cart = currentUser != null
                ? cartService.getOrCreateCartForUser(currentUser)
                : cartService.getOrCreateCartForGuest(sessionId);

        Order order = orderService.createFromCart(
                cart, currentUser,
                request.recipientName, request.recipientPhone,
                request.shippingAddress,
                Order.PaymentMethod.valueOf(request.paymentMethod),
                request.note
        );

        return ResponseEntity.ok(ApiResponse.success("Đặt hàng thành công", toResponse(order)));
    }

    // GET /orders/my  (lịch sử đơn hàng của user)
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getMyOrders(
            @RequestAttribute User currentUser,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OrderResponse> orders = orderService
                .getOrdersByUser(currentUser.getId(), pageable)
                .map(this::toResponse);

        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    // GET /orders/{orderCode}  (xem chi tiết đơn hàng)
    @GetMapping("/{orderCode}")
    public ResponseEntity<ApiResponse<OrderResponse>> getByCode(
            @PathVariable String orderCode) {

        Order order = orderService.findByOrderCode(orderCode);
        return ResponseEntity.ok(ApiResponse.success(toResponse(order)));
    }

    // GET /orders  (Admin/Staff xem tất cả đơn theo status)
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OrderResponse> orders;

        if (status != null) {
            orders = orderService
                    .getOrdersByStatus(Order.OrderStatus.valueOf(status), pageable)
                    .map(this::toResponse);
        } else {
            orders = orderService.getOrdersByUser(null, pageable).map(this::toResponse);
        }

        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    // PATCH /orders/{id}/status  (Admin/Staff cập nhật trạng thái)
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestAttribute User currentUser) {

        Order order = orderService.updateStatus(id, Order.OrderStatus.valueOf(status), currentUser);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái thành công", toResponse(order)));
    }

    // PATCH /orders/{id}/cancel  (User hoặc Staff hủy đơn)
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            @RequestAttribute User currentUser) {

        Order order = orderService.cancelOrder(id, reason, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Hủy đơn hàng thành công", toResponse(order)));
    }

    // ==================== MAPPER ====================

    private OrderResponse toResponse(Order order) {
        OrderResponse dto = new OrderResponse();
        dto.id              = order.getId();
        dto.orderCode       = order.getOrderCode();
        dto.recipientName   = order.getRecipientName();
        dto.recipientPhone  = order.getRecipientPhone();
        dto.shippingAddress = order.getShippingAddress();
        dto.subtotal        = order.getSubtotal();
        dto.shippingFee     = order.getShippingFee();
        dto.discountAmount  = order.getDiscountAmount();
        dto.total           = order.getTotal();
        dto.status          = order.getStatus().name();
        dto.paymentMethod   = order.getPaymentMethod().name();
        dto.paymentStatus   = order.getPaymentStatus().name();
        dto.note            = order.getNote();
        dto.createdAt       = order.getCreatedAt().toString();

        if (order.getItems() != null) {
            dto.items = order.getItems().stream().map(item -> {
                OrderItemResponse itemDto = new OrderItemResponse();
                itemDto.laptopName  = item.getLaptopName();
                itemDto.variantInfo = item.getVariantInfo();
                itemDto.unitPrice   = item.getUnitPrice();
                itemDto.quantity    = item.getQuantity();
                itemDto.subtotal    = item.getSubtotal();
                return itemDto;
            }).collect(Collectors.toList());
        }

        return dto;
    }

    // ========== DTOs ==========

    @Getter @Setter
    static class CreateOrderRequest {
        @NotBlank(message = "Tên người nhận không được để trống")
        public String recipientName;

        @NotBlank(message = "Số điện thoại không được để trống")
        public String recipientPhone;

        @NotBlank(message = "Địa chỉ giao hàng không được để trống")
        public String shippingAddress;

        @NotNull(message = "Phương thức thanh toán không được để trống")
        public String paymentMethod;   // COD, BANK_TRANSFER, VNPAY, MOMO

        public String note;
    }

    @Getter @Setter
    static class OrderResponse {
        public Long id;
        public String orderCode;
        public String recipientName;
        public String recipientPhone;
        public String shippingAddress;
        public BigDecimal subtotal;
        public BigDecimal shippingFee;
        public BigDecimal discountAmount;
        public BigDecimal total;
        public String status;
        public String paymentMethod;
        public String paymentStatus;
        public String note;
        public String createdAt;
        public List<OrderItemResponse> items;
    }

    @Getter @Setter
    static class OrderItemResponse {
        public String laptopName;
        public String variantInfo;
        public BigDecimal unitPrice;
        public int quantity;
        public BigDecimal subtotal;
    }
}
