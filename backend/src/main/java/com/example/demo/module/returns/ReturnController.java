package com.example.demo.module.returns;

import com.example.demo.common.ApiResponse;
import com.example.demo.module.order.Order;
import com.example.demo.module.order.OrderRepository;
import com.example.demo.module.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/returns")
@RequiredArgsConstructor
public class ReturnController {

    private final ReturnRepository returnRepository;
    private final OrderRepository orderRepository;

    private static final int RETURN_WINDOW_DAYS = 7;

    // Danh sách lý do trả hàng thường gặp
    public static final List<String> RETURN_REASONS = List.of(
            "Lỗi màn hình (dead pixel, flicker)",
            "Lỗi bàn phím / touchpad",
            "Lỗi pin (không sạc, chai pin)",
            "Lỗi loa / micro",
            "Máy bị treo / khởi động lại đột ngột",
            "Không đúng cấu hình đã đặt",
            "Máy bị xước / hỏng vỏ khi nhận",
            "Không hài lòng với sản phẩm",
            "Khác"
    );

    // GET /returns/reasons — lấy danh sách lý do
    @GetMapping("/reasons")
    public ResponseEntity<ApiResponse<List<String>>> getReasons() {
        return ResponseEntity.ok(ApiResponse.success(RETURN_REASONS));
    }

    // POST /returns — khách gửi yêu cầu trả hàng
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<ReturnResponse>> createReturn(
            @RequestAttribute User currentUser,
            @RequestBody CreateReturnRequest req) {

        Order order = orderRepository.findById(req.orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));

        if (order.getUser() == null || !order.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Bạn không có quyền trả đơn hàng này");
        }

        if (!"DELIVERED".equals(order.getStatus().name())) {
            throw new RuntimeException("Chỉ có thể trả hàng sau khi đã nhận");
        }

        LocalDateTime deadline = order.getUpdatedAt().plusDays(RETURN_WINDOW_DAYS);
        if (LocalDateTime.now().isAfter(deadline)) {
            throw new RuntimeException("Đã hết thời hạn trả hàng (7 ngày sau khi nhận)");
        }

        if (returnRepository.existsByOrderIdAndUserId(req.orderId, currentUser.getId())) {
            throw new RuntimeException("Bạn đã gửi yêu cầu trả hàng cho đơn này rồi");
        }

        // Tính tiền hoàn và xác định items trả
        BigDecimal refundAmount;
        String returnedItemIds = null;
        if (req.orderItemIds != null && !req.orderItemIds.isEmpty()) {
            // Partial return: subtotal already includes warrantyFee
            BigDecimal selectedTotal = order.getItems().stream()
                    .filter(item -> req.orderItemIds.contains(item.getId()))
                    .map(com.example.demo.module.order.OrderItem::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            // Deduct proportional discount
            BigDecimal orderSubtotal = order.getSubtotal() != null ? order.getSubtotal() : BigDecimal.ZERO;
            BigDecimal discount = order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO;
            if (discount.compareTo(BigDecimal.ZERO) > 0 && orderSubtotal.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal ratio = selectedTotal.divide(orderSubtotal, 6, java.math.RoundingMode.HALF_UP);
                selectedTotal = selectedTotal.subtract(discount.multiply(ratio).setScale(0, java.math.RoundingMode.HALF_UP));
            }
            refundAmount = selectedTotal.max(BigDecimal.ZERO);
            returnedItemIds = req.orderItemIds.stream()
                    .map(String::valueOf).collect(Collectors.joining(","));
        } else {
            // Full return: use order.total which includes shippingFee, warranty, minus discount
            refundAmount = order.getTotal();
        }

        Return ret = new Return();
        ret.setOrder(order);
        ret.setUser(currentUser);
        ret.setReason(req.reason);
        ret.setDescription(req.description);
        ret.setBankName(req.bankName);
        ret.setBankAccountNumber(req.bankAccountNumber);
        ret.setBankAccountName(req.bankAccountName);
        ret.setReturnType(returnedItemIds != null ? "PARTIAL" : "FULL");
        ret.setReturnedItemIds(returnedItemIds);
        ret.setStatus("PENDING");
        ret.setRefundAmount(refundAmount);
        returnRepository.save(ret);

        return ResponseEntity.ok(ApiResponse.success("Gửi yêu cầu trả hàng thành công", toResponse(ret)));
    }

    // POST /returns/{id}/upload-image — upload ảnh máy hoàn trả
    @PostMapping("/{id}/upload-image")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<String>> uploadImage(
            @PathVariable Long id,
            @RequestAttribute User currentUser,
            @RequestParam("file") MultipartFile file) throws IOException {

        Return ret = returnRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu trả hàng"));

        if (!ret.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Bạn không có quyền thực hiện hành động này");
        }

        String ext = getExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID() + ext;
        Path uploadDir = Paths.get("uploads/returns");
        Files.createDirectories(uploadDir);
        Files.copy(file.getInputStream(), uploadDir.resolve(filename));

        String url = "/uploads/returns/" + filename;
        ret.setReturnImageUrl(url);
        returnRepository.save(ret);

        return ResponseEntity.ok(ApiResponse.success("Upload thành công", url));
    }

    // GET /returns/my — yêu cầu trả hàng của tôi
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<List<ReturnResponse>>> getMyReturns(
            @RequestAttribute User currentUser) {
        List<ReturnResponse> data = returnRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId())
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    // GET /returns/my/order/{orderId} — lấy yêu cầu trả của đơn cụ thể
    @GetMapping("/my/order/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<ReturnResponse>> getMyReturnByOrder(
            @PathVariable Long orderId,
            @RequestAttribute User currentUser) {
        ReturnResponse dto = returnRepository.findByOrderIdAndUserId(orderId, currentUser.getId())
                .map(this::toResponse).orElse(null);
        return ResponseEntity.ok(ApiResponse.success(dto));
    }

    // ==================== ADMIN ====================

    // GET /returns/admin — admin lấy tất cả yêu cầu trả
    @GetMapping("/admin")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Page<ReturnResponse>>> adminGetAll(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<ReturnResponse> data = (status != null
                ? returnRepository.findByStatusOrderByCreatedAtDesc(status, pageable)
                : returnRepository.findAllByOrderByCreatedAtDesc(pageable))
                .map(this::toResponse);
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    // PATCH /returns/{id}/status — admin cập nhật trạng thái
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<ReturnResponse>> updateStatus(
            @PathVariable Long id,
            @RequestAttribute User currentUser,
            @RequestBody UpdateStatusRequest req) {

        Return ret = returnRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu trả hàng"));

        ret.setStatus(req.status);
        if (req.note != null) ret.setNote(req.note);
        ret.setHandledBy(currentUser);
        returnRepository.save(ret);

        if ("REFUNDED".equals(req.status)) {
            Order order = ret.getOrder();
            order.setStatus(Order.OrderStatus.RETURNED);
            orderRepository.save(order);
        }

        return ResponseEntity.ok(ApiResponse.success("Cập nhật thành công", toResponse(ret)));
    }

    private ReturnResponse toResponse(Return r) {
        ReturnResponse dto = new ReturnResponse();
        dto.id = r.getId();
        dto.orderId = r.getOrder().getId();
        dto.orderCode = r.getOrder().getOrderCode();
        dto.userName = r.getUser() != null ? r.getUser().getFullName() : "Khách";
        dto.userPhone = r.getUser() != null ? r.getUser().getPhone() : null;
        dto.reason = r.getReason();
        dto.description = r.getDescription();
        dto.returnImageUrl = r.getReturnImageUrl();
        dto.bankName = r.getBankName();
        dto.bankAccountNumber = r.getBankAccountNumber();
        dto.bankAccountName = r.getBankAccountName();
        dto.returnType = r.getReturnType();
        dto.returnedItemIds = r.getReturnedItemIds();
        dto.status = r.getStatus();
        dto.refundAmount = r.getRefundAmount();
        dto.note = r.getNote();
        dto.createdAt = r.getCreatedAt();
        dto.handledBy = r.getHandledBy() != null ? r.getHandledBy().getFullName() : null;
        dto.orderTotal = r.getOrder().getTotal();

        // Populate returned items with serialNumbers
        var allItems = r.getOrder().getItems();
        if (allItems != null) {
            java.util.Set<Long> returnedIds = null;
            if (r.getReturnedItemIds() != null) {
                returnedIds = java.util.Arrays.stream(r.getReturnedItemIds().split(","))
                        .map(String::trim).map(Long::parseLong)
                        .collect(java.util.stream.Collectors.toSet());
            }
            final java.util.Set<Long> finalReturnedIds = returnedIds;
            dto.returnedItems = allItems.stream()
                    .filter(item -> finalReturnedIds == null || finalReturnedIds.contains(item.getId()))
                    .map(item -> {
                        OrderItemDto itemDto = new OrderItemDto();
                        itemDto.id = item.getId();
                        itemDto.laptopName = item.getLaptopName();
                        itemDto.variantInfo = item.getVariantInfo();
                        itemDto.quantity = item.getQuantity();
                        itemDto.subtotal = item.getSubtotal();
                        itemDto.serialNumber = item.getSerialNumber();
                        itemDto.warrantyMonths = item.getWarrantyMonths();
                        return itemDto;
                    }).collect(java.util.stream.Collectors.toList());
        }
        return dto;
    }

    private String getExtension(String filename) {
        if (filename == null) return ".jpg";
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot) : ".jpg";
    }

    // ---------- DTOs ----------

    public static class CreateReturnRequest {
        public Long orderId;
        public List<Long> orderItemIds; // null/empty = trả toàn bộ
        public String reason;
        public String description;
        public String bankName;
        public String bankAccountNumber;
        public String bankAccountName;
    }

    public static class UpdateStatusRequest {
        public String status; // ACCEPTED, RECEIVED, REFUNDED, REJECTED
        public String note;
    }

    public static class OrderItemDto {
        public Long id;
        public String laptopName;
        public String variantInfo;
        public Integer quantity;
        public BigDecimal subtotal;
        public String serialNumber;
        public Integer warrantyMonths;
    }

    public static class ReturnResponse {
        public Long id;
        public Long orderId;
        public String orderCode;
        public String userName;
        public String userPhone;
        public String reason;
        public String description;
        public String returnImageUrl;
        public String bankName;
        public String bankAccountNumber;
        public String bankAccountName;
        public String returnType;      // FULL | PARTIAL
        public String returnedItemIds; // comma-separated orderItemIds, null=full
        public String status;
        public BigDecimal refundAmount;
        public BigDecimal orderTotal;
        public String note;
        public String handledBy;
        public LocalDateTime createdAt;
        public List<OrderItemDto> returnedItems;
    }
}
