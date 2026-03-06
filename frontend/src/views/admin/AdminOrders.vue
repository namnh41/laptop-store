<template>
    <div>
        <div class="card border-0 shadow-sm p-3 mb-3">
            <div class="d-flex gap-2">
                <select v-model="filterStatus" class="form-select form-select-sm" style="width:auto"
                    @change="fetchOrders">
                    <option value="">Tất cả</option>
                    <option value="PENDING">Chờ xác nhận</option>
                    <option value="CONFIRMED">Đã xác nhận</option>
                    <option value="SHIPPING">Đang giao</option>
                    <option value="DELIVERED">Đã giao</option>
                    <option value="CANCELLED">Đã huỷ</option>
                </select>
                <span class="text-muted small align-self-center">Tổng: {{ totalElements }} đơn</span>
            </div>
        </div>
        <div class="card border-0 shadow-sm">
            <div class="card-body p-0">
                <div v-if="loading" class="text-center py-4">
                    <div class="spinner-border text-primary"></div>
                </div>
                <div v-else class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>Mã đơn</th>
                                <th>Người nhận</th>
                                <th>SĐT</th>
                                <th>Tổng tiền</th>
                                <th>Trạng thái</th>
                                <th>Ngày đặt</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="order in orders" :key="order.id">
                                <td class="fw-bold text-primary">{{ order.orderCode }}</td>
                                <td>{{ order.recipientName }}</td>
                                <td>{{ order.recipientPhone }}</td>
                                <td class="text-danger fw-bold">{{ formatPrice(order.total) }}</td>
                                <td><span class="badge" :class="statusBadge(order.status)">{{ statusLabel(order.status)
                                        }}</span></td>
                                <td class="text-muted small">{{ formatDate(order.createdAt) }}</td>
                                <td>
                                    <div class="d-flex gap-1">
                                        <button class="btn btn-sm btn-outline-primary"
                                            @click="selectedOrder = order">Xem</button>
                                        <select v-if="canUpdate(order.status)" class="form-select form-select-sm"
                                            style="width:120px" @change="updateStatus(order, $event.target.value)">
                                            <option value="">Cập nhật</option>
                                            <option v-for="s in nextStatuses(order.status)" :key="s.value"
                                                :value="s.value">{{ s.label }}</option>
                                        </select>
                                    </div>
                                </td>
                            </tr>
                            <tr v-if="orders.length === 0">
                                <td colspan="7" class="text-center text-muted py-3">Không có đơn hàng</td>
                            </tr>
                        </tbody>
                    </table>
                </div>
                <div class="p-3 border-top" v-if="totalPages > 1">
                    <ul class="pagination pagination-sm justify-content-center mb-0">
                        <li class="page-item" :class="{ disabled: currentPage === 0 }"><button class="page-link"
                                @click="goToPage(currentPage - 1)">«</button></li>
                        <li v-for="p in totalPages" :key="p" class="page-item" :class="{ active: currentPage === p - 1 }">
                            <button class="page-link" @click="goToPage(p - 1)">{{ p }}</button></li>
                        <li class="page-item" :class="{ disabled: currentPage === totalPages - 1 }"><button class="page-link"
                                @click="goToPage(currentPage + 1)">»</button></li>
                    </ul>
                </div>
            </div>
        </div>

        <!-- Modal chi tiết -->
        <div v-if="selectedOrder" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold">{{ selectedOrder.orderCode }}</h5>
                        <button class="btn-close" @click="selectedOrder = null"></button>
                    </div>
                    <div class="modal-body">
                        <div class="row g-3 mb-3">
                            <div class="col-md-6">
                                <p class="mb-1"><strong>Người nhận:</strong> {{ selectedOrder.recipientName }}</p>
                                <p class="mb-1"><strong>SĐT:</strong> {{ selectedOrder.recipientPhone }}</p>
                                <p class="mb-1"><strong>Địa chỉ:</strong> {{ selectedOrder.shippingAddress }}</p>
                            </div>
                            <div class="col-md-6">
                                <p class="mb-1"><strong>Thanh toán:</strong> {{ selectedOrder.paymentMethod }}</p>
                                <p class="mb-1"><strong>Trạng thái:</strong> <span class="badge ms-1"
                                        :class="statusBadge(selectedOrder.status)">{{ statusLabel(selectedOrder.status)
                                        }}</span></p>
                                <p class="mb-1"><strong>Ghi chú:</strong> {{ selectedOrder.note || '—' }}</p>
                            </div>
                        </div>
                        <table class="table table-sm">
                            <thead class="table-light">
                                <tr>
                                    <th>Sản phẩm</th>
                                    <th>Cấu hình</th>
                                    <th>Đơn giá</th>
                                    <th>SL</th>
                                    <th>Thành tiền</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr v-for="item in selectedOrder.items" :key="item.laptopName">
                                    <td>{{ item.laptopName }}</td>
                                    <td class="text-muted small">{{ item.variantInfo }}</td>
                                    <td>{{ formatPrice(item.unitPrice) }}</td>
                                    <td>{{ item.quantity }}</td>
                                    <td class="text-danger fw-bold">{{ formatPrice(item.subtotal) }}</td>
                                </tr>
                            </tbody>
                            <tfoot>
                                <tr>
                                    <td colspan="4" class="text-end fw-bold">Tổng:</td>
                                    <td class="text-danger fw-bold">{{ formatPrice(selectedOrder.total) }}</td>
                                </tr>
                            </tfoot>
                        </table>
                    </div>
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
const filterStatus = ref('')
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const selectedOrder = ref(null)

onMounted(() => fetchOrders())

async function fetchOrders() {
    loading.value = true
    try {
        const params = { page: currentPage.value, size: 15 }
        if (filterStatus.value) params.status = filterStatus.value
        const res = await api.get('/orders', { params })
        const data = res.data.data
        orders.value = data.content || []
        totalPages.value = data.totalPages || 0
        totalElements.value = data.totalElements || 0
    } catch (e) { console.error(e) }
    finally { loading.value = false }
}

async function updateStatus(order, status) {
    if (!status) return
    try {
        await api.patch(`/orders/${order.id}/status?status=${status}`)
        await fetchOrders()
    } catch (e) { alert(e.response?.data?.message || 'Lỗi cập nhật') }
}

function goToPage(page) {
    if (page < 0 || page >= totalPages.value) return
    currentPage.value = page
    fetchOrders()
}

function canUpdate(s) { return ['PENDING', 'CONFIRMED', 'SHIPPING'].includes(s) }
function nextStatuses(s) {
    return {
        PENDING: [{ value: 'CONFIRMED', label: 'Xác nhận' }, { value: 'CANCELLED', label: 'Huỷ' }],
        CONFIRMED: [{ value: 'SHIPPING', label: 'Giao hàng' }, { value: 'CANCELLED', label: 'Huỷ' }],
        SHIPPING: [{ value: 'DELIVERED', label: 'Đã giao' }]
    }[s] || []
}
function statusLabel(s) { return { PENDING: 'Chờ xác nhận', CONFIRMED: 'Đã xác nhận', SHIPPING: 'Đang giao', DELIVERED: 'Đã giao', CANCELLED: 'Đã huỷ' }[s] || s }
function statusBadge(s) { return { PENDING: 'bg-warning text-dark', CONFIRMED: 'bg-info', SHIPPING: 'bg-primary', DELIVERED: 'bg-success', CANCELLED: 'bg-danger' }[s] || 'bg-secondary' }
function formatPrice(p) { return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p) }
function formatDate(d) { return new Date(d).toLocaleDateString('vi-VN') }
</script>