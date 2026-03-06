<!-- src/views/CartView.vue -->
<template>
    <div class="container py-4">
        <h3 class="fw-bold mb-4">🛒 Giỏ hàng</h3>

        <!-- Loading -->
        <div v-if="cartStore.loading" class="text-center py-5">
            <div class="spinner-border text-primary"></div>
        </div>

        <!-- Giỏ hàng trống -->
        <div v-else-if="!cartStore.cart.items?.length" class="text-center py-5">
            <div class="fs-1 mb-3">🛒</div>
            <h5>Giỏ hàng trống</h5>
            <p class="text-muted">Hãy thêm sản phẩm vào giỏ hàng</p>
            <RouterLink to="/laptops" class="btn btn-primary">Tiếp tục mua sắm</RouterLink>
        </div>

        <div v-else class="row g-4">

            <!-- Danh sách sản phẩm -->
            <div class="col-lg-8">
                <div class="card border-0 shadow-sm">
                    <div class="card-body p-0">
                        <div v-for="(item, index) in cartStore.cart.items" :key="item.variantId" class="p-3"
                            :class="{ 'border-top': index > 0 }">
                            <div class="d-flex gap-3">

                                <!-- Ảnh -->
                                <img :src="item.thumbnail || '/placeholder.jpg'" :alt="item.laptopName" class="rounded"
                                    style="width: 100px; height: 80px; object-fit: cover; flex-shrink: 0">

                                <!-- Thông tin -->
                                <div class="flex-grow-1">
                                    <h6 class="fw-bold mb-1">{{ item.laptopName }}</h6>
                                    <p class="text-muted small mb-2">{{ item.variantInfo }}</p>
                                    <span class="text-danger fw-bold">
                                        {{ formatPrice(item.unitPrice) }}
                                    </span>
                                </div>

                                <!-- Số lượng + xóa -->
                                <div class="d-flex flex-column align-items-end justify-content-between">
                                    <!-- Số lượng -->
                                    <div class="input-group input-group-sm" style="width: 110px">
                                        <button class="btn btn-outline-secondary" @click="decreaseQty(item)"
                                            :disabled="updating">−</button>
                                        <input type="number" class="form-control text-center" :value="item.quantity"
                                            min="1" :max="item.stock" @change="changeQty(item, $event)"
                                            :disabled="updating">
                                        <button class="btn btn-outline-secondary" @click="increaseQty(item)"
                                            :disabled="updating || item.quantity >= item.stock">+</button>
                                    </div>

                                    <!-- Subtotal + xóa -->
                                    <div class="text-end">
                                        <div class="fw-bold text-danger">
                                            {{ formatPrice(item.subtotal) }}
                                        </div>
                                        <button class="btn btn-link btn-sm text-danger p-0 mt-1"
                                            @click="removeItem(item.variantId)" :disabled="updating">
                                            🗑 Xóa
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Nút xóa tất cả -->
                <div class="mt-2 text-end">
                    <button class="btn btn-outline-danger btn-sm" @click="clearCart">
                        🗑 Xóa tất cả
                    </button>
                </div>
            </div>

            <!-- Tóm tắt đơn hàng -->
            <div class="col-lg-4">
                <div class="card border-0 shadow-sm p-3 sticky-top" style="top: 70px">
                    <h5 class="fw-bold mb-3">Tóm tắt đơn hàng</h5>

                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted">Tạm tính ({{ cartStore.totalItems }} sản phẩm)</span>
                        <span>{{ formatPrice(cartStore.totalPrice) }}</span>
                    </div>
                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted">Phí vận chuyển</span>
                        <span class="text-success">Miễn phí</span>
                    </div>
                    <hr>
                    <div class="d-flex justify-content-between mb-3">
                        <span class="fw-bold">Tổng cộng</span>
                        <span class="fw-bold text-danger fs-5">
                            {{ formatPrice(cartStore.totalPrice) }}
                        </span>
                    </div>

                    <RouterLink to="/checkout" class="btn btn-primary w-100 btn-lg">
                        Tiến hành đặt hàng →
                    </RouterLink>
                    <RouterLink to="/laptops" class="btn btn-outline-secondary w-100 mt-2">
                        ← Tiếp tục mua sắm
                    </RouterLink>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useCartStore } from '../stores/cartStore'

const cartStore = useCartStore()
const updating = ref(false)

onMounted(() => cartStore.fetchCart())

async function increaseQty(item) {
    if (item.quantity >= item.stock) return
    updating.value = true
    try {
        await cartStore.updateQuantity(item.variantId, item.quantity + 1)
    } finally {
        updating.value = false
    }
}

async function decreaseQty(item) {
    if (item.quantity <= 1) {
        await removeItem(item.variantId)
        return
    }
    updating.value = true
    try {
        await cartStore.updateQuantity(item.variantId, item.quantity - 1)
    } finally {
        updating.value = false
    }
}

async function changeQty(item, event) {
    const qty = parseInt(event.target.value)
    if (!qty || qty < 1) return
    updating.value = true
    try {
        await cartStore.updateQuantity(item.variantId, Math.min(qty, item.stock))
    } finally {
        updating.value = false
    }
}

async function removeItem(variantId) {
    updating.value = true
    try {
        await cartStore.removeItem(variantId)
    } finally {
        updating.value = false
    }
}

async function clearCart() {
    if (!confirm('Bạn có chắc muốn xóa toàn bộ giỏ hàng?')) return
    await cartStore.clearCart()
}

function formatPrice(price) {
    return new Intl.NumberFormat('vi-VN', {
        style: 'currency',
        currency: 'VND'
    }).format(price)
}
</script>