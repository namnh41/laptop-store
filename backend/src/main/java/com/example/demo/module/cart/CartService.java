package com.example.demo.module.cart;

import com.example.demo.module.product.LaptopVariant;
import com.example.demo.module.product.ProductService;
import com.example.demo.module.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;

    // ==================== LẤY GIỎ HÀNG ====================
    
    // Lấy hoặc tạo mới giỏ hàng cho user
    public Cart getOrCreateCartForUser(User user) {
        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(user);
                    return cartRepository.save(cart);
                });
    }

    // Lấy hoặc tạo mới giỏ hàng cho guest
    public Cart getOrCreateCartForGuest(String sessionId) {
        return cartRepository.findBySessionId(sessionId)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setSessionId(sessionId);
                    return cartRepository.save(cart);
                });
    }

    // ==================== THÊM VÀO GIỎ ====================

    @Transactional
    public Cart addItem(Cart cart, Long variantId, int quantity) {
        LaptopVariant variant = productService.findVariantById(variantId);

        if (variant.getStock() < quantity) {
            throw new RuntimeException("Sản phẩm không đủ hàng");
        }

        // Nếu variant đã có trong giỏ → cộng thêm số lượng
        cartItemRepository.findByCartIdAndVariantId(cart.getId(), variantId)
                .ifPresentOrElse(
                        existingItem -> {
                            int newQty = existingItem.getQuantity() + quantity;
                            if (variant.getStock() < newQty) {
                                throw new RuntimeException("Sản phẩm không đủ hàng");
                            }
                            existingItem.setQuantity(newQty);
                            cartItemRepository.save(existingItem);
                        },
                        () -> {
                            CartItem item = new CartItem();
                            item.setCart(cart);
                            item.setVariant(variant);
                            item.setQuantity(quantity);
                            cartItemRepository.save(item);
                        }
                );

        return cartRepository.findById(cart.getId()).orElseThrow();
    }

    // ==================== CẬP NHẬT SỐ LƯỢNG ====================

    @Transactional
    public void updateQuantity(Cart cart, Long variantId, int quantity) {
        CartItem item = cartItemRepository.findByCartIdAndVariantId(cart.getId(), variantId)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không có trong giỏ hàng"));

        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            LaptopVariant variant = productService.findVariantById(variantId);
            if (variant.getStock() < quantity) {
                throw new RuntimeException("Sản phẩm không đủ hàng");
            }
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }
    }

    // ==================== XÓA KHỎI GIỎ ====================

    @Transactional
    public void removeItem(Cart cart, Long variantId) {
        cartItemRepository.findByCartIdAndVariantId(cart.getId(), variantId)
                .ifPresent(cartItemRepository::delete);
    }

    @Transactional
    public void clearCart(Cart cart) {
        cartItemRepository.deleteByCartId(cart.getId());
    }

    // ==================== MERGE GIỎ GUEST → USER ====================
    // Khi guest đăng nhập, merge giỏ hàng guest vào giỏ hàng user

    @Transactional
    public void mergeGuestCartToUser(String sessionId, User user) {
        cartRepository.findBySessionId(sessionId).ifPresent(guestCart -> {
            Cart userCart = getOrCreateCartForUser(user);

            guestCart.getItems().forEach(guestItem -> {
                cartItemRepository.findByCartIdAndVariantId(userCart.getId(), guestItem.getVariant().getId())
                        .ifPresentOrElse(
                                userItem -> {
                                    userItem.setQuantity(userItem.getQuantity() + guestItem.getQuantity());
                                    cartItemRepository.save(userItem);
                                },
                                () -> {
                                    guestItem.setCart(userCart);
                                    cartItemRepository.save(guestItem);
                                }
                        );
            });

            cartRepository.delete(guestCart);
        });
    }
}
