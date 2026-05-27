<!-- src/views/admin/AdminDashboard.vue -->
<template>
    <div>
        <div class="row g-3 mb-4">
            <div class="col-md-3" v-for="stat in stats" :key="stat.label">
                <div class="card border-0 shadow-sm p-3">
                    <div class="d-flex justify-content-between align-items-center">
                        <div>
                            <p class="text-muted small mb-1">{{ stat.label }}</p>
                            <h4 class="fw-bold mb-0">{{ stat.value }}</h4>
                        </div>
                        <div class="fs-2">{{ stat.icon }}</div>
                    </div>
                </div>
            </div>
        </div>
        <div class="card border-0 shadow-sm">
            <div class="card-body">
                <h6 class="fw-bold mb-3">📦 Đơn hàng gần đây</h6>
                <div v-if="loading" class="text-center py-3">
                    <div class="spinner-border spinner-border-sm text-primary"></div>
                </div>
                <div v-else class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead class="table-light">
                            <tr>
                                <th>Mã đơn</th>
                                <th>Khách hàng</th>
                                <th>Tổng tiền</th>
                                <th>Trạng thái</th>
                                <th>Ngày đặt</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="order in orders" :key="order.id">
                                <td class="fw-bold text-primary">{{ order.orderCode }}</td>
                                <td>{{ order.customerName || order.recipientName }}</td>
                                <td class="text-danger fw-bold">{{ formatPrice(order.finalAmount || order.total) }}</td>
                                <td>
                                    <span class="badge" :class="statusBadge(order.status)">
                                        {{ statusLabel(order.status) }}
                                    </span>
                                </td>
                                <td class="text-muted small">{{ formatDate(order.createdAt) }}</td>
                            </tr>
                            <tr v-if="orders.length === 0">
                                <td colspan="5" class="text-center text-muted py-3">Chưa có đơn hàng</td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api/axios'

const orders = ref([])
const loading = ref(false)
const stats = ref([
    { label: 'Tổng đơn hàng', value: '—', icon: '📦' },
    { label: 'Doanh thu', value: '—', icon: '💰' },
    { label: 'Đang giao', value: '—', icon: '🚚' },
    { label: 'Đã huỷ', value: '—', icon: '❌' },
])

onMounted(async () => {
    loading.value = true
    try {
        const [ordersRes, statsRes] = await Promise.all([
            api.get('/orders/admin', { params: { page: 0, size: 10 } }),
            api.get('/orders/admin/dashboard-stats'),
        ])
        orders.value = ordersRes.data.data?.content || []
        const s = statsRes.data.data || {}
        const total = (s.PENDING || 0) + (s.CONFIRMED || 0) + (s.SHIPPING || 0) + (s.DELIVERED || 0) + (s.CANCELLED || 0) + (s.RETURNED || 0)
        stats.value[0].value = total
        stats.value[1].value = formatPrice(s.REVENUE || 0)
        stats.value[2].value = s.SHIPPING || 0
        stats.value[3].value = s.CANCELLED || 0
    } catch (e) { console.error(e) }
    finally { loading.value = false }
})

function statusLabel(s) {
    return { PENDING: 'Chờ xác nhận', CONFIRMED: 'Đã xác nhận', SHIPPING: 'Đang giao', DELIVERED: 'Đã giao', CANCELLED: 'Đã huỷ' }[s] || s
}
function statusBadge(s) {
    return { PENDING: 'bg-warning text-dark', CONFIRMED: 'bg-info', SHIPPING: 'bg-primary', DELIVERED: 'bg-success', CANCELLED: 'bg-danger' }[s] || 'bg-secondary'
}
function formatPrice(p) { return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p) }
function formatDate(d) { return new Date(d).toLocaleDateString('vi-VN') }
</script>