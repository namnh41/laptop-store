<!-- src/views/OrdersView.vue -->
<template>
    <div class="min-vh-100 py-5" style="background: var(--bg-gradient);">
        <div class="container">
            <h3 class="fw-bold mb-4 px-2">📦 Đơn hàng của tôi</h3>

            <div v-if="loading" class="text-center py-5">
                <div class="spinner-border text-primary" style="width: 3rem; height: 3rem;"></div>
                <p class="text-muted mt-3 fw-medium">Đang tải đơn hàng...</p>
            </div>

            <div v-else-if="orders.length === 0" class="text-center py-5">
                <div class="card glass-card border-0 p-5 mx-auto" style="max-width: 500px;">
                    <div class="fs-1 mb-3">🛍️</div>
                    <h4 class="fw-bold">Chưa có đơn hàng nào</h4>
                    <p class="text-muted mb-4">Bạn chưa thực hiện giao dịch nào. Hãy bắt đầu mua sắm ngay nhé!</p>
                    <RouterLink to="/laptops" class="btn btn-primary btn-lg rounded-pill px-5 shadow-sm">Mua sắm ngay</RouterLink>
                </div>
            </div>

            <div v-else class="row justify-content-center">
                <div class="col-lg-10">
                    <div v-for="order in orders" :key="order.id" class="card glass-card border-0 p-4 mb-4" style="border-radius: 1rem;">
                        
                        <!-- Header đơn hàng -->
                        <div class="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2 border-bottom pb-3">
                            <div>
                                <span class="fw-bold text-primary fs-5">#{{ order.orderCode }}</span>
                                <span class="text-muted small ms-3 fw-medium"><i class="bi bi-clock me-1"></i> {{ formatDate(order.createdAt) }}</span>
                            </div>
                            <div class="d-flex gap-2 align-items-center">
                                <span class="badge rounded-pill px-3 py-2 fs-6 shadow-sm" :class="statusBadge(order.status)">
                                    {{ statusLabel(order.status) }}
                                </span>
                                <button v-if="order.status === 'PENDING'" class="btn btn-outline-danger btn-sm rounded-pill px-3 shadow-sm"
                                    @click="cancelOrder(order)">
                                    <i class="bi bi-x-circle me-1"></i> Huỷ đơn
                                </button>
                            </div>
                        </div>

                        <!-- Tracking steps -->
                        <div class="mb-5 mt-2 px-md-4">
                            <div class="d-flex justify-content-between position-relative">
                                <!-- Line nền -->
                                <div class="position-absolute bg-light rounded"
                                    style="height: 4px; top: 18px; left: 10%; right: 10%; z-index: 0"></div>
                                <!-- Line tiến trình -->
                                <div class="position-absolute bg-primary rounded shadow-sm"
                                    :style="{ height: '4px', top: '18px', left: '10%', width: trackingWidth(order.status), zIndex: 1, transition: 'width 0.6s ease-in-out' }">
                                </div>

                                <div v-for="step in trackingSteps" :key="step.status"
                                    class="d-flex flex-column align-items-center" style="z-index: 2; width: 20%">
                                    <div class="rounded-circle d-flex align-items-center justify-content-center fw-bold shadow-sm transition-all"
                                        style="width: 40px; height: 40px; font-size: 18px" :class="isStepDone(order.status, step.status)
                                            ? 'bg-primary text-white transform-scale-110'
                                            : 'bg-white border text-muted'">
                                        {{ isStepDone(order.status, step.status) ? '✓' : step.icon }}
                                    </div>
                                    <small class="text-center mt-2 fw-medium text-uppercase" style="font-size: 0.7rem; letter-spacing: 0.5px;"
                                        :class="isStepDone(order.status, step.status) ? 'text-primary' : 'text-muted'">
                                        {{ step.label }}
                                    </small>
                                </div>
                            </div>
                        </div>

                        <!-- Cancelled banner -->
                        <div v-if="order.status === 'CANCELLED'" class="alert alert-danger py-2 small fw-medium mb-4 border-0 shadow-sm rounded-3">
                            <i class="bi bi-exclamation-circle-fill me-1"></i> Đơn hàng đã bị huỷ
                        </div>

                        <!-- Sản phẩm -->
                        <div class="bg-light bg-opacity-50 rounded-3 p-3 mb-4">
                            <div v-for="(item, idx) in order.items" :key="item.laptopName"
                                class="d-flex gap-3 align-items-center py-2" :class="{'border-top': idx > 0}">
                                <div class="rounded bg-white p-1 shadow-sm">
                                    <img :src="item.thumbnail || 'https://placehold.co/60x40'" style="width: 60px; height: 40px; object-fit: contain;">
                                </div>
                                <div class="flex-grow-1">
                                    <p class="mb-0 fw-bold text-dark">{{ item.laptopName }}</p>
                                    <p class="mb-0 text-muted" style="font-size: 0.8rem">{{ item.variantInfo }}</p>
                                </div>
                                <div class="text-end">
                                    <p class="mb-1 small text-muted fw-medium">SL: {{ item.quantity }}</p>
                                    <p class="mb-0 fw-bold text-danger">{{ formatPrice(item.subtotal) }}</p>
                                </div>
                            </div>
                        </div>

                        <!-- Footer -->
                        <div class="d-flex justify-content-between align-items-center bg-white p-3 rounded-3 shadow-sm border">
                            <div class="small text-muted fw-medium">
                                <span class="d-block mb-1"><i class="bi bi-credit-card-2-front text-primary me-1"></i> {{ paymentLabel(order.paymentMethod) }}</span>
                                <span class="d-block"><i class="bi bi-geo-alt-fill text-danger me-1"></i> {{ order.shippingAddress }}</span>
                            </div>
                            <div class="text-end">
                                <span class="text-muted small fw-medium text-uppercase">Thành tiền</span>
                                <div class="fw-bold text-danger fs-4">
                                    {{ formatPrice(order.total) }}
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Phân trang -->
                    <nav v-if="totalPages > 1" class="mt-4">
                        <ul class="pagination justify-content-center pagination-lg shadow-sm rounded-pill overflow-hidden d-inline-flex">
                            <li class="page-item" :class="{ disabled: currentPage === 0 }">
                                <button class="page-link border-0 text-dark" @click="goToPage(currentPage - 1)">«</button>
                            </li>
                            <li v-for="p in totalPages" :key="p" class="page-item" :class="{ active: currentPage === p - 1 }">
                                <button class="page-link border-0" :class="currentPage === p - 1 ? 'bg-primary text-white fw-bold' : 'text-dark'" @click="goToPage(p - 1)">{{ p }}</button>
                            </li>
                            <li class="page-item" :class="{ disabled: currentPage === totalPages - 1 }">
                                <button class="page-link border-0 text-dark" @click="goToPage(currentPage + 1)">»</button>
                            </li>
                        </ul>
                    </nav>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { orderApi } from '../api/productApi'
import api from '../api/axios'

const orders = ref([])
const loading = ref(false)
const currentPage = ref(0)
const totalPages = ref(0)

const trackingSteps = [
    { status: 'PENDING', icon: '📋', label: 'Chờ xác nhận' },
    { status: 'CONFIRMED', icon: '✅', label: 'Đã xác nhận' },
    { status: 'SHIPPING', icon: '🚚', label: 'Đang giao' },
    { status: 'DELIVERED', icon: '🎉', label: 'Đã giao' },
]

const statusOrder = ['PENDING', 'CONFIRMED', 'SHIPPING', 'DELIVERED']

onMounted(() => fetchOrders())

async function fetchOrders() {
    loading.value = true
    try {
        const res = await orderApi.getMyOrders(currentPage.value)
        const data = res.data.data
        orders.value = data.content || []
        totalPages.value = data.totalPages || 0
    } catch (e) { console.error(e) }
    finally { loading.value = false }
}

async function cancelOrder(order) {
    if (!confirm('Bạn có chắc muốn huỷ đơn hàng này?')) return
    try {
        await api.patch(`/orders/${order.id}/cancel`)
        await fetchOrders()
    } catch (e) {
        alert(e.response?.data?.message || 'Lỗi huỷ đơn hàng')
    }
}

function goToPage(page) {
    if (page < 0 || page >= totalPages.value) return
    currentPage.value = page
    fetchOrders()
}

function isStepDone(currentStatus, stepStatus) {
    if (currentStatus === 'CANCELLED') return false
    return statusOrder.indexOf(currentStatus) >= statusOrder.indexOf(stepStatus)
}

function trackingWidth(status) {
    if (status === 'CANCELLED') return '0%'
    const idx = statusOrder.indexOf(status)
    const widths = ['0%', '26%', '53%', '80%']
    return widths[idx] || '0%'
}

function statusLabel(s) {
    return { PENDING: 'Chờ xác nhận', CONFIRMED: 'Đã xác nhận', SHIPPING: 'Đang giao', DELIVERED: 'Đã giao', CANCELLED: 'Đã huỷ' }[s] || s
}

function statusBadge(s) {
    return { PENDING: 'bg-warning text-dark', CONFIRMED: 'bg-info', SHIPPING: 'bg-primary', DELIVERED: 'bg-success', CANCELLED: 'bg-danger' }[s] || 'bg-secondary'
}

function paymentLabel(m) {
    return { COD: 'Tiền mặt (COD)', BANK_TRANSFER: 'Chuyển khoản', VNPAY: 'VNPay', MOMO: 'MoMo' }[m] || m
}

function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p)
}

function formatDate(d) {
    return new Date(d).toLocaleDateString('vi-VN')
}
</script>