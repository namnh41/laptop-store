<!-- src/views/OrdersView.vue -->
<template>
    <div class="container py-4">
        <h3 class="fw-bold mb-4">📦 Đơn hàng của tôi</h3>

        <div v-if="loading" class="text-center py-5">
            <div class="spinner-border text-primary"></div>
        </div>

        <div v-else-if="orders.length === 0" class="text-center py-5">
            <div class="fs-1">📦</div>
            <h5>Chưa có đơn hàng nào</h5>
            <RouterLink to="/laptops" class="btn btn-primary mt-2">Mua sắm ngay</RouterLink>
        </div>

        <div v-else>
            <div v-for="order in orders" :key="order.id" class="card border-0 shadow-sm mb-3">
                <div class="card-body">

                    <!-- Header đơn hàng -->
                    <div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
                        <div>
                            <span class="fw-bold text-primary">{{ order.orderCode }}</span>
                            <span class="text-muted small ms-2">{{ formatDate(order.createdAt) }}</span>
                        </div>
                        <div class="d-flex gap-2 align-items-center">
                            <span class="badge" :class="statusBadge(order.status)">
                                {{ statusLabel(order.status) }}
                            </span>
                            <button v-if="order.status === 'PENDING'" class="btn btn-outline-danger btn-sm"
                                @click="cancelOrder(order)">
                                Huỷ đơn
                            </button>
                        </div>
                    </div>

                    <!-- Tracking steps -->
                    <div class="mb-3">
                        <div class="d-flex justify-content-between position-relative">
                            <!-- Line nền -->
                            <div class="position-absolute bg-light"
                                style="height:3px; top:14px; left:10%; right:10%; z-index:0"></div>
                            <!-- Line tiến trình -->
                            <div class="position-absolute bg-primary"
                                :style="{ height: '3px', top: '14px', left: '10%', width: trackingWidth(order.status), zIndex: 1, transition: 'width 0.5s' }">
                            </div>

                            <div v-for="step in trackingSteps" :key="step.status"
                                class="d-flex flex-column align-items-center" style="z-index:2; width:20%">
                                <div class="rounded-circle d-flex align-items-center justify-content-center fw-bold"
                                    style="width:30px; height:30px; font-size:14px" :class="isStepDone(order.status, step.status)
                                        ? 'bg-primary text-white'
                                        : 'bg-light border text-muted'">
                                    {{ isStepDone(order.status, step.status) ? '✓' : step.icon }}
                                </div>
                                <small class="text-center mt-1" style="font-size:0.7rem"
                                    :class="isStepDone(order.status, step.status) ? 'text-primary fw-bold' : 'text-muted'">
                                    {{ step.label }}
                                </small>
                            </div>
                        </div>
                    </div>

                    <!-- Cancelled banner -->
                    <div v-if="order.status === 'CANCELLED'" class="alert alert-danger py-2 small mb-3">
                        ❌ Đơn hàng đã bị huỷ
                    </div>

                    <!-- Sản phẩm -->
                    <div v-for="item in order.items" :key="item.laptopName"
                        class="d-flex gap-3 align-items-center py-2 border-top">
                        <div class="flex-grow-1">
                            <p class="mb-0 fw-bold small">{{ item.laptopName }}</p>
                            <p class="mb-0 text-muted" style="font-size:0.75rem">{{ item.variantInfo }}</p>
                        </div>
                        <div class="text-end">
                            <p class="mb-0 small text-muted">x{{ item.quantity }}</p>
                            <p class="mb-0 fw-bold text-danger small">{{ formatPrice(item.subtotal) }}</p>
                        </div>
                    </div>

                    <!-- Footer -->
                    <div class="d-flex justify-content-between align-items-center mt-3 pt-2 border-top">
                        <div class="small text-muted">
                            💳 {{ paymentLabel(order.paymentMethod) }}
                            · 📍 {{ order.shippingAddress }}
                        </div>
                        <div class="fw-bold text-danger">
                            Tổng: {{ formatPrice(order.total) }}
                        </div>
                    </div>
                </div>
            </div>

            <!-- Phân trang -->
            <nav v-if="totalPages > 1">
                <ul class="pagination justify-content-center">
                    <li class="page-item" :class="{ disabled: currentPage === 0 }">
                        <button class="page-link" @click="goToPage(currentPage - 1)">«</button>
                    </li>
                    <li v-for="p in totalPages" :key="p" class="page-item" :class="{ active: currentPage === p - 1 }">
                        <button class="page-link" @click="goToPage(p - 1)">{{ p }}</button>
                    </li>
                    <li class="page-item" :class="{ disabled: currentPage === totalPages - 1 }">
                        <button class="page-link" @click="goToPage(currentPage + 1)">»</button>
                    </li>
                </ul>
            </nav>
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