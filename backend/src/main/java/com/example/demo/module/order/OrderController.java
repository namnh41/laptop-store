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
import java.util.Optional;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final com.example.demo.module.order.OrderRepository orderRepository;
    private final com.example.demo.module.coupon.CouponRepository couponRepository;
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
                request.note,
                request.variantIds,
                request.couponCode,
                request.shippingMethod,
                request.warrantyMap
        );

        return ResponseEntity.ok(ApiResponse.success("Đặt hàng thành công", toResponse(order)));
    }

    // POST /orders/buy-now  (đặt hàng mua ngay, không qua giỏ hàng)
    @PostMapping("/buy-now")
    public ResponseEntity<ApiResponse<OrderResponse>> createBuyNowOrder(
            @RequestAttribute(required = false) User currentUser,
            @Valid @RequestBody BuyNowRequest request) {

        Order order = orderService.createBuyNow(
                request.variantId,
                request.quantity,
                currentUser,
                request.recipientName,
                request.recipientPhone,
                request.shippingAddress,
                Order.PaymentMethod.valueOf(request.paymentMethod),
                request.note,
                request.couponCode,
                request.shippingMethod,
                request.warrantyMonths
        );

        return ResponseEntity.ok(ApiResponse.success("Đặt hàng thành công", toResponse(order)));
    }

    // GET /orders/my/pending-vnpay  (đơn VNPay chưa thanh toán của user)
    @GetMapping("/my/pending-vnpay")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<OrderResponse>> getPendingVnpayOrder(
            @RequestAttribute User currentUser) {

        return ResponseEntity.ok(ApiResponse.success(
                orderService.getPendingVnpayOrder(currentUser.getId())
                        .map(this::toResponse)
                        .orElse(null)
        ));
    }

    // POST /orders/{id}/cancel-vnpay  (user hủy đơn VNPay, trả về giỏ hàng)
    @PostMapping("/{id}/cancel-vnpay")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<String>> cancelVnpayOrder(
            @PathVariable Long id,
            @RequestAttribute User currentUser) {

        orderService.cancelVnpayOrder(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Đã hủy đơn hàng và trả sản phẩm về giỏ hàng", null));
    }

    // GET /orders/my  (lịch sử đơn hàng của user)
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getMyOrders(
            @RequestAttribute User currentUser,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false)    String status) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OrderResponse> orders;
        if (status != null && !status.isBlank()) {
            try {
                Order.OrderStatus s = Order.OrderStatus.valueOf(status.toUpperCase());
                orders = orderService.getOrdersByUserAndStatus(currentUser.getId(), s, pageable).map(this::toResponse);
            } catch (IllegalArgumentException e) {
                orders = orderService.getOrdersByUser(currentUser.getId(), pageable).map(this::toResponse);
            }
        } else {
            orders = orderService.getOrdersByUser(currentUser.getId(), pageable).map(this::toResponse);
        }
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    // GET /orders/{orderCode}  (xem chi tiết đơn hàng)
    @GetMapping("/{orderCode}")
    public ResponseEntity<ApiResponse<OrderResponse>> getByCode(
            @PathVariable String orderCode) {

        Order order = orderService.findByOrderCode(orderCode);
        return ResponseEntity.ok(ApiResponse.success(toResponse(order)));
    }

    // GET /orders  (Admin/Staff xem tất cả đơn theo status hoặc theo userId)
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OrderResponse> orders;

        if (userId != null) {
            orders = orderService.getOrdersByUser(userId, pageable).map(this::toResponse);
        } else if (status != null) {
            orders = orderService
                    .getOrdersByStatus(Order.OrderStatus.valueOf(status), pageable)
                    .map(this::toResponse);
        } else {
            orders = orderRepository.findAll(pageable).map(this::toResponse);
        }

        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    // GET /orders/admin  (Admin xem tất cả đơn, filter + search + phân trang)
    @GetMapping("/admin")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getAdminOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String channel,
            @RequestParam(required = false) String shippingMethod,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Order.OrderStatus orderStatus = status != null ? Order.OrderStatus.valueOf(status) : null;
        Page<OrderResponse> orders = orderService.searchOrders(orderStatus, channel, shippingMethod, keyword, pageable)
                .map(this::toResponse);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    // GET /orders/admin/count-by-status
    @GetMapping("/admin/count-by-status")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Map<String, Long>>> countByStatus() {
        Map<String, Long> counts = orderService.countByStatus();
        return ResponseEntity.ok(ApiResponse.success(counts));
    }

    // GET /orders/admin/dashboard-stats
    @GetMapping("/admin/dashboard-stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dashboardStats() {
        return ResponseEntity.ok(ApiResponse.success(orderService.dashboardStats()));
    }

    // GET /orders/admin/{id}  (Admin xem chi tiết đơn theo id)
    @GetMapping("/admin/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<OrderResponse>> getAdminOrderById(@PathVariable Long id) {
        Order order = orderService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(toAdminDetailResponse(order)));
    }

    // PATCH /orders/{id}/status  (Admin/Staff cập nhật trạng thái)
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @RequestAttribute User currentUser) {

        String status = body.get("status");
        Order order = orderService.updateStatus(id, Order.OrderStatus.valueOf(status), currentUser);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái thành công", toResponse(order)));
    }

    // PATCH /orders/{id}/cancel  (User hoặc Staff hủy đơn)
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body,
            @RequestAttribute User currentUser) {

        String reason = body != null ? body.get("reason") : null;
        Order order = orderService.cancelOrder(id, reason, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Hủy đơn hàng thành công", toResponse(order)));
    }

    // ==================== MAPPER ====================

    private OrderResponse toAdminDetailResponse(Order order) {
        OrderResponse dto = toResponse(order);
        dto.customerName    = order.getRecipientName();
        dto.customerPhone   = order.getRecipientPhone();
        dto.customerEmail   = order.getUser() != null ? order.getUser().getEmail() : null;
        dto.cancelReason    = order.getCancelledReason();
        dto.couponCode      = order.getCouponCode() != null ? order.getCouponCode() : null;
        dto.channel         = order.getChannel();
        dto.totalAmount     = order.getSubtotal();
        dto.finalAmount     = order.getTotal();
        dto.shippingAddress = order.getShippingAddress();
        if (order.getItems() != null) {
            dto.items = order.getItems().stream().map(item -> {
                OrderItemResponse i = new OrderItemResponse();
                i.id          = item.getId();
                i.laptopName  = item.getLaptopName();
                i.variantInfo = item.getVariantInfo();
                i.price       = item.getUnitPrice();
                i.quantity    = item.getQuantity();
                i.thumbnail     = item.getVariant() != null && item.getVariant().getLaptop() != null
                        ? item.getVariant().getLaptop().getThumbnail() : null;
                i.serialNumber  = item.getSerialNumber();
                i.warrantyMonths = item.getWarrantyMonths();
                i.warrantyFee    = item.getWarrantyFee();
                if (item.getVariant() != null && item.getVariant().getLaptop() != null) {
                    var laptop = item.getVariant().getLaptop();
                    if (laptop.getBrand()    != null) i.brandId    = laptop.getBrand().getId();
                    if (laptop.getCategory() != null) i.categoryId = laptop.getCategory().getId();
                }
                return i;
            }).collect(Collectors.toList());
        }
        return dto;
    }

    private OrderResponse toResponse(Order order) {
        OrderResponse dto = new OrderResponse();
        dto.id              = order.getId();
        dto.orderCode       = order.getOrderCode();
        dto.recipientName   = order.getRecipientName();
        dto.recipientPhone  = order.getRecipientPhone();
        dto.customerName    = order.getRecipientName();
        dto.customerPhone   = order.getRecipientPhone();
        dto.shippingAddress = order.getShippingAddress();
        dto.subtotal        = order.getSubtotal();
        dto.shippingFee     = order.getShippingFee();
        dto.discountAmount  = order.getDiscountAmount();
        dto.totalAmount     = order.getSubtotal();
        dto.finalAmount     = order.getTotal();
        dto.total           = order.getTotal();
        dto.status          = order.getStatus().name();
        dto.paymentMethod   = order.getPaymentMethod().name();
        dto.paymentStatus   = order.getPaymentStatus().name();
        dto.note            = order.getNote();
        dto.cancelReason    = order.getCancelledReason();
        dto.couponCode      = order.getCouponCode() != null ? order.getCouponCode() : null;
        dto.channel         = order.getChannel();
        dto.shippingMethod  = order.getShippingMethod();
        dto.itemCount       = order.getItems() != null ? order.getItems().size() : 0;
        dto.staffName       = order.getStaff() != null ? order.getStaff().getFullName() : null;
        // Coupon type info cho frontend tính giảm theo từng máy
        if (order.getCouponCode() != null) {
            couponRepository.findByCode(order.getCouponCode()).ifPresent(c -> {
                dto.couponType       = c.getCouponType();
                dto.couponBrandId    = c.getBrandId();
                dto.couponCategoryId = c.getCategoryId();
            });
        }
        dto.createdAt       = order.getCreatedAt().toString();
        dto.updatedAt       = order.getUpdatedAt() != null ? order.getUpdatedAt().toString() : null;

        if (order.getItems() != null) {
            dto.items = order.getItems().stream().map(item -> {
                OrderItemResponse itemDto = new OrderItemResponse();
                itemDto.id            = item.getId();
                itemDto.laptopName    = item.getLaptopName();
                itemDto.variantInfo   = item.getVariantInfo();
                itemDto.unitPrice     = item.getUnitPrice();
                itemDto.price         = item.getUnitPrice() != null ? item.getUnitPrice() : item.getSubtotal();
                itemDto.quantity      = item.getQuantity();
                itemDto.subtotal      = item.getSubtotal();
                itemDto.serialNumber  = item.getSerialNumber();
                itemDto.warrantyMonths = item.getWarrantyMonths();
                itemDto.warrantyFee    = item.getWarrantyFee();
                return itemDto;
            }).collect(Collectors.toList());
        }

        return dto;
    }

    // ========== DTOs ==========

    @Getter @Setter
    static class BuyNowRequest {
        @NotNull(message = "Sản phẩm không được để trống")
        public Long variantId;

        public int quantity = 1;

        @NotBlank(message = "Tên người nhận không được để trống")
        public String recipientName;

        @NotBlank(message = "Số điện thoại không được để trống")
        public String recipientPhone;

        @NotBlank(message = "Địa chỉ giao hàng không được để trống")
        public String shippingAddress;

        @NotNull(message = "Phương thức thanh toán không được để trống")
        public String paymentMethod;

        public String note;

        public String couponCode;

        public String shippingMethod = "STANDARD";

        public Integer warrantyMonths = 6;
    }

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

        public List<Long> variantIds;

        public String couponCode;

        public String shippingMethod = "STANDARD";

        public java.util.Map<Long, Integer> warrantyMap; // variantId -> warrantyMonths
    }

    @Getter @Setter
    static class OrderResponse {
        public Long id;
        public String orderCode;
        public String recipientName;
        public String recipientPhone;
        public String customerName;
        public String customerPhone;
        public String customerEmail;
        public String shippingAddress;
        public BigDecimal subtotal;
        public BigDecimal shippingFee;
        public BigDecimal discountAmount;
        public BigDecimal totalAmount;
        public BigDecimal finalAmount;
        public BigDecimal total;
        public String status;
        public String paymentMethod;
        public String paymentStatus;
        public String note;
        public String cancelReason;
        public String couponCode;
        public int itemCount;
        public String channel;
        public String shippingMethod;
        public String staffName;
        public String couponType;
        public Integer couponBrandId;
        public Integer couponCategoryId;
        public String createdAt;
        public String updatedAt;
        public List<OrderItemResponse> items;
    }

    @Getter @Setter
    static class OrderItemResponse {
        public Long id;
        public String laptopName;
        public String variantInfo;
        public BigDecimal unitPrice;
        public BigDecimal price;
        public int quantity;
        public BigDecimal subtotal;
        public String thumbnail;
        public String serialNumber;
        public Integer brandId;
        public Integer categoryId;
        public Integer warrantyMonths;
        public BigDecimal warrantyFee;
    }
    // POST /orders/pos  — Tạo đơn hàng tại quầy (không cần cart)
    @PostMapping("/pos")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<OrderResponse>> createPosOrder(
            @RequestBody PosOrderRequest request,
            @RequestAttribute User currentUser) {

        Order order = orderService.createPosOrder(request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Đơn hàng tạo thành công", toAdminDetailResponse(order)));
    }
}
