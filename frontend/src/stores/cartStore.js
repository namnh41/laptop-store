// src/stores/cartStore.js
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { cartApi } from '../api/productApi'

export const useCartStore = defineStore('cart', () => {

    const cart = ref({ items: [], total: 0, totalItems: 0 })
    const loading = ref(false)

    const totalItems = computed(() => cart.value.totalItems || 0)
    const totalPrice = computed(() => cart.value.total || 0)

    // Lấy giỏ hàng
    async function fetchCart() {
        loading.value = true
        try {
            const res = await cartApi.getCart()
            cart.value = res.data.data
        } catch (e) {
            console.error('Lỗi lấy giỏ hàng:', e)
        } finally {
            loading.value = false
        }
    }

    // Thêm vào giỏ
    async function addToCart(variantId, quantity = 1) {
        const res = await cartApi.addItem(variantId, quantity)
        cart.value = res.data.data
        return res.data
    }

    // Cập nhật số lượng
    async function updateQuantity(variantId, quantity) {
        await cartApi.updateItem(variantId, quantity)
        await fetchCart()
    }

    // Xóa khỏi giỏ
    async function removeItem(variantId) {
        await cartApi.removeItem(variantId)
        await fetchCart()
    }

    // Xóa toàn bộ
    async function clearCart() {
        await cartApi.clearCart()
        cart.value = { items: [], total: 0, totalItems: 0 }
    }

    return { cart, loading, totalItems, totalPrice, fetchCart, addToCart, updateQuantity, removeItem, clearCart }
})