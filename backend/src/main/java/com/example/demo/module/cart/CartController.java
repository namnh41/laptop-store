package com.example.demo.module.cart;

import com.example.demo.common.ApiResponse;
import com.example.demo.module.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // GET /cart
    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart(
            @RequestAttribute(required = false) User currentUser,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId) {

        Cart cart = resolveCart(currentUser, sessionId);
        return ResponseEntity.ok(ApiResponse.success(toResponse(cart)));
    }

    // POST /cart/items
    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(
            @RequestAttribute(required = false) User currentUser,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @Valid @RequestBody AddItemRequest request) {

        Cart cart = resolveCart(currentUser, sessionId);
        Cart updated = cartService.addItem(cart, request.variantId, request.quantity);
        return ResponseEntity.ok(ApiResponse.success("Đã thêm vào giỏ hàng", toResponse(updated)));
    }

    // PUT /cart/items/{variantId}
    @PutMapping("/items/{variantId}")
    public ResponseEntity<ApiResponse<Void>> updateQuantity(
            @RequestAttribute(required = false) User currentUser,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @PathVariable Long variantId,
            @Valid @RequestBody UpdateQuantityRequest request) {

        Cart cart = resolveCart(currentUser, sessionId);
        cartService.updateQuantity(cart, variantId, request.quantity);
        return ResponseEntity.ok(ApiResponse.success("Đã cập nhật giỏ hàng"));
    }

    // DELETE /cart/items/{variantId}
    @DeleteMapping("/items/{variantId}")
    public ResponseEntity<ApiResponse<Void>> removeItem(
            @RequestAttribute(required = false) User currentUser,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @PathVariable Long variantId) {

        Cart cart = resolveCart(currentUser, sessionId);
        cartService.removeItem(cart, variantId);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa khỏi giỏ hàng"));
    }

    // DELETE /cart
    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart(
            @RequestAttribute(required = false) User currentUser,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId) {

        Cart cart = resolveCart(currentUser, sessionId);
        cartService.clearCart(cart);
        return ResponseEntity.ok(ApiResponse.success("Đã xóa toàn bộ giỏ hàng"));
    }

    // POST /cart/merge  (gọi sau khi guest đăng nhập)
    @PostMapping("/merge")
    public ResponseEntity<ApiResponse<Void>> mergeCart(
            @RequestAttribute User currentUser,
            @RequestHeader("X-Session-Id") String sessionId) {

        cartService.mergeGuestCartToUser(sessionId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Đã merge giỏ hàng"));
    }

    // ==================== PRIVATE ====================

    private Cart resolveCart(User user, String sessionId) {
        if (user != null) {
            return cartService.getOrCreateCartForUser(user);
        }
        if (sessionId != null && !sessionId.isBlank()) {
            return cartService.getOrCreateCartForGuest(sessionId);
        }
        throw new RuntimeException("Vui lòng đăng nhập hoặc cung cấp Session ID");
    }

    private CartResponse toResponse(Cart cart) {
        CartResponse dto = new CartResponse();
        dto.cartId = cart.getId();

        if (cart.getItems() != null) {
            dto.items = cart.getItems().stream().map(item -> {
                CartItemResponse itemDto = new CartItemResponse();
                itemDto.variantId   = item.getVariant().getId();
                itemDto.laptopName  = item.getVariant().getLaptop().getName();
                itemDto.thumbnail   = item.getVariant().getLaptop().getThumbnail();
                itemDto.variantInfo = item.getVariant().getOptionValues().stream()
                        .map(ov -> ov.getValue())
                        .collect(Collectors.joining(" / "));
                itemDto.unitPrice   = item.getVariant().getCurrentPrice();
                itemDto.quantity    = item.getQuantity();
                itemDto.subtotal    = itemDto.unitPrice.multiply(BigDecimal.valueOf(itemDto.quantity));
                itemDto.stock       = item.getVariant().getStock();
                var laptop = item.getVariant().getLaptop();
                itemDto.brandId    = laptop.getBrand() != null ? laptop.getBrand().getId() : null;
                itemDto.categoryId = laptop.getCategory() != null ? laptop.getCategory().getId() : null;
                return itemDto;
            }).collect(Collectors.toList());

            dto.total = dto.items.stream()
                    .map(i -> i.subtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            dto.totalItems = dto.items.stream().mapToInt(i -> i.quantity).sum();
        }

        return dto;
    }

    // ========== DTOs ==========

    @Getter @Setter
    static class AddItemRequest {
        @NotNull(message = "Variant không được để trống")
        public Long variantId;

        @Positive(message = "Số lượng phải lớn hơn 0")
        public int quantity = 1;
    }

    @Getter @Setter
    static class UpdateQuantityRequest {
        @PositiveOrZero(message = "Số lượng không được âm")
        public int quantity;
    }

    @Getter @Setter
    static class CartResponse {
        public Long cartId;
        public List<CartItemResponse> items;
        public BigDecimal total;
        public int totalItems;
    }

    @Getter @Setter
    static class CartItemResponse {
        public Long variantId;
        public String laptopName;
        public String thumbnail;
        public String variantInfo;   // "i7 / 16GB / 512GB / Silver"
        public BigDecimal unitPrice;
        public int quantity;
        public BigDecimal subtotal;
        public int stock;
        public Integer brandId;
        public Integer categoryId;
    }
}
