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

                    <!-- Header: chọn tất cả -->
                    <div class="p-3 border-bottom d-flex align-items-center gap-3 bg-light rounded-top">
                        <input type="checkbox" class="form-check-input mt-0" style="width:18px;height:18px"
                            :checked="isAllSelected"
                            :indeterminate.prop="isIndeterminate"
                            @change="toggleSelectAll">
                        <span class="text-muted small fw-bold">
                            Chọn tất cả ({{ cartStore.cart.items.length }} sản phẩm)
                        </span>
                        <button v-if="selectedIds.length > 0" class="btn btn-outline-danger btn-sm ms-auto"
                            @click="clearCart">
                            🗑 Xóa tất cả
                        </button>
                    </div>

                    <!-- Danh sách item -->
                    <div class="card-body p-0">
                        <div v-for="(item, index) in cartStore.cart.items" :key="item.variantId"
                            class="p-3 d-flex gap-3 align-items-center"
                            :class="{ 'border-top': index > 0, 'bg-primary bg-opacity-10': isSelected(item.variantId) }"
                            style="transition: background .15s">

                            <!-- Checkbox -->
                            <input type="checkbox" class="form-check-input mt-0 flex-shrink-0"
                                style="width:18px;height:18px;cursor:pointer"
                                :checked="isSelected(item.variantId)"
                                @change="toggleSelect(item.variantId)">

                            <!-- Ảnh -->
                            <img :src="item.thumbnail || '/placeholder.jpg'" :alt="item.laptopName"
                                class="rounded flex-shrink-0"
                                style="width:90px;height:72px;object-fit:cover;cursor:pointer"
                                @click="toggleSelect(item.variantId)">

                            <!-- Thông tin -->
                            <div class="flex-grow-1 min-w-0">
                                <h6 class="fw-bold mb-1 text-truncate">{{ item.laptopName }}</h6>
                                <p class="text-muted small mb-1">{{ item.variantInfo }}</p>
                                <span class="text-danger fw-bold">{{ formatPrice(item.unitPrice) }}</span>
                            </div>

                            <!-- Số lượng + xóa -->
                            <div class="d-flex flex-column align-items-end justify-content-between gap-2 flex-shrink-0">
                                <div class="input-group input-group-sm" style="width:110px">
                                    <button class="btn btn-outline-secondary" @click="decreaseQty(item)"
                                        :disabled="updating">−</button>
                                    <input type="number" class="form-control text-center" :value="item.quantity"
                                        min="1" :max="item.stock" @change="changeQty(item, $event)"
                                        :disabled="updating">
                                    <button class="btn btn-outline-secondary" @click="increaseQty(item)"
                                        :disabled="updating || item.quantity >= item.stock">+</button>
                                </div>
                                <div class="text-end">
                                    <div class="fw-bold text-danger">{{ formatPrice(item.subtotal) }}</div>
                                    <button class="btn btn-link btn-sm text-danger p-0"
                                        @click="removeItem(item.variantId)" :disabled="updating">
                                        🗑 Xóa
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Tóm tắt -->
            <div class="col-lg-4">
                <div class="card border-0 shadow-sm p-3 sticky-top" style="top:70px">
                    <h5 class="fw-bold mb-3">Tóm tắt đơn hàng</h5>

                    <div v-if="selectedIds.length === 0" class="text-center text-muted py-3 small">
                        Chưa chọn sản phẩm nào
                    </div>

                    <template v-else>
                        <div class="d-flex justify-content-between mb-2 small">
                            <span class="text-muted">Đã chọn</span>
                            <span class="fw-bold">{{ selectedIds.length }} / {{ cartStore.cart.items.length }} sản phẩm</span>
                        </div>
                        <div class="d-flex justify-content-between mb-2">
                            <span class="text-muted">Tạm tính</span>
                            <span>{{ formatPrice(selectedTotal) }}</span>
                        </div>
                        <div class="d-flex justify-content-between mb-2">
                            <span class="text-muted">Phí vận chuyển</span>
                            <span>{{ formatPrice(SHIPPING_FEE) }}</span>
                        </div>
                        <hr>
                        <div class="d-flex justify-content-between mb-3">
                            <span class="fw-bold">Tổng cộng</span>
                            <span class="fw-bold text-danger fs-5">{{ formatPrice(selectedTotal + SHIPPING_FEE) }}</span>
                        </div>
                    </template>

                    <button class="btn btn-primary w-100 btn-lg"
                        :disabled="selectedIds.length === 0"
                        @click="goToCheckout">
                        Thanh toán {{ selectedIds.length > 0 ? `(${selectedIds.length})` : '' }} →
                    </button>
                    <RouterLink to="/laptops" class="btn btn-outline-secondary w-100 mt-2">
                        ← Tiếp tục mua sắm
                    </RouterLink>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '../stores/cartStore'

const cartStore = useCartStore()
const router = useRouter()
const updating = ref(false)

const SHIPPING_FEE = 50_000

// ==================== SELECTION ====================

const selectedIds = ref([])

const isSelected = (variantId) => selectedIds.value.includes(variantId)

const isAllSelected = computed(() =>
    cartStore.cart.items?.length > 0 &&
    cartStore.cart.items.every(item => selectedIds.value.includes(item.variantId))
)

const isIndeterminate = computed(() =>
    selectedIds.value.length > 0 && !isAllSelected.value
)

const selectedItems = computed(() =>
    (cartStore.cart.items || []).filter(item => selectedIds.value.includes(item.variantId))
)

const selectedTotal = computed(() =>
    selectedItems.value.reduce((sum, item) => sum + item.subtotal, 0)
)

function toggleSelect(variantId) {
    const idx = selectedIds.value.indexOf(variantId)
    if (idx >= 0) selectedIds.value.splice(idx, 1)
    else selectedIds.value.push(variantId)
}

function toggleSelectAll() {
    if (isAllSelected.value) {
        selectedIds.value = []
    } else {
        selectedIds.value = cartStore.cart.items.map(i => i.variantId)
    }
}

function goToCheckout() {
    if (selectedIds.value.length === 0) return
    cartStore.setSelectedForCheckout(selectedIds.value)
    router.push('/checkout')
}

// ==================== CART ACTIONS ====================

onMounted(async () => {
    await cartStore.fetchCart()
    // Mặc định chọn tất cả
    selectedIds.value = (cartStore.cart.items || []).map(i => i.variantId)
})

async function increaseQty(item) {
    if (item.quantity >= item.stock) return
    updating.value = true
    try { await cartStore.updateQuantity(item.variantId, item.quantity + 1) }
    finally { updating.value = false }
}

async function decreaseQty(item) {
    if (item.quantity <= 1) { await removeItem(item.variantId); return }
    updating.value = true
    try { await cartStore.updateQuantity(item.variantId, item.quantity - 1) }
    finally { updating.value = false }
}

async function changeQty(item, event) {
    const qty = parseInt(event.target.value)
    if (!qty || qty < 1) return
    updating.value = true
    try { await cartStore.updateQuantity(item.variantId, Math.min(qty, item.stock)) }
    finally { updating.value = false }
}

async function removeItem(variantId) {
    updating.value = true
    try {
        await cartStore.removeItem(variantId)
        // Bỏ chọn item đã xóa
        const idx = selectedIds.value.indexOf(variantId)
        if (idx >= 0) selectedIds.value.splice(idx, 1)
    } finally { updating.value = false }
}

async function clearCart() {
    if (!confirm('Bạn có chắc muốn xóa toàn bộ giỏ hàng?')) return
    await cartStore.clearCart()
    selectedIds.value = []
}

function formatPrice(price) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price)
}
</script>
