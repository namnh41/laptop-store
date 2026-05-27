<!-- src/views/admin/AdminOrders.vue -->
<template>
    <div>
        <!-- Toolbar -->
        <div class="card border-0 shadow-sm p-3 mb-3">
            <div class="d-flex gap-2 flex-wrap justify-content-between">
                <div class="d-flex gap-2 flex-wrap">
                    <input v-model="keyword" class="form-control form-control-sm" style="width:220px"
                        placeholder="Mã đơn, tên khách..." @input="fetchOrders">
                    <select v-model="filterStatus" class="form-select form-select-sm" style="width:160px"
                        @change="fetchOrders">
                        <option value="">Tất cả trạng thái</option>
                        <option v-for="s in statuses" :key="s.value" :value="s.value">{{ s.label }}</option>
                    </select>
                    <select v-model="filterChannel" class="form-select form-select-sm" style="width:150px"
                        @change="fetchOrders">
                        <option value="">Tất cả kênh</option>
                        <option value="ONLINE">🌐 Online</option>
                        <option value="POS">🖥 Tại quầy</option>
                    </select>
                    <select v-model="filterShipping" class="form-select form-select-sm" style="width:160px"
                        @change="fetchOrders">
                        <option value="">Tất cả vận chuyển</option>
                        <option value="STANDARD">📦 Tiêu chuẩn</option>
                        <option value="EXPRESS">⚡ Hỏa tốc</option>
                    </select>
                </div>
                <div class="d-flex gap-2">
                    <span class="text-muted small align-self-center">Tổng: {{ totalElements }} đơn</span>
                </div>
            </div>
        </div>

        <!-- Stat cards -->
        <div class="row g-3 mb-3">
            <div v-for="s in statuses" :key="s.value" class="col">
                <div class="card border-0 shadow-sm text-center p-3 cursor-pointer"
                    :class="filterStatus === s.value ? 'border-primary border' : ''" style="cursor:pointer"
                    @click="filterByStatus(s.value)">
                    <div class="fs-4 mb-1">{{ s.icon }}</div>
                    <div class="fw-bold">{{ statusCount[s.value] || 0 }}</div>
                    <div class="small text-muted">{{ s.label }}</div>
                </div>
            </div>
        </div>

        <!-- Table -->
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
                                <th>Khách hàng</th>
                                <th>Sản phẩm</th>
                                <th>Tổng tiền</th>
                                <th>Thanh toán</th>
                                <th>Trạng thái</th>
                                <th>Kênh</th>
                                <th>Ngày đặt</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="order in orders" :key="order.id">
                                <td>
                                    <span class="fw-bold font-monospace text-primary">
                                        #{{ order.orderCode }}
                                    </span>
                                </td>
                                <td>
                                    <p class="mb-0 fw-bold small">{{ order.customerName }}</p>
                                    <p class="mb-0 text-muted small">{{ order.customerPhone }}</p>
                                </td>
                                <td class="small text-muted">{{ order.itemCount }} sản phẩm</td>
                                <td class="fw-bold text-danger">{{ formatPrice(order.finalAmount) }}</td>
                                <td>
                                    <span class="badge" :class="paymentBadge(order.paymentMethod)">
                                        {{ order.paymentMethod }}
                                    </span>
                                </td>
                                <td>
                                    <span class="badge" :class="statusBadge(order.status)">
                                        {{ statusLabel(order.status) }}
                                    </span>
                                </td>
                                <td>
                                    <span class="badge"
                                        :class="order.channel === 'POS' ? 'bg-light text-dark border' : 'bg-light text-dark border'"
                                        style="font-size:0.7rem">
                                        {{ order.channel === 'POS' ? '🖥 Tại quầy' : '🌐 Online' }}
                                    </span>
                                </td>
                                <td class="small text-muted">{{ formatDate(order.createdAt) }}</td>
                                <td>
                                    <div class="d-flex gap-1">
                                        <button class="btn btn-sm btn-outline-primary" @click="viewDetail(order)">Chi
                                            tiết</button>
                                    </div>
                                </td>
                            </tr>
                            <tr v-if="orders.length === 0">
                                <td colspan="9" class="text-center text-muted py-4">Không có đơn hàng</td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <!-- Phân trang -->
                <div class="p-3 border-top d-flex justify-content-between align-items-center" v-if="totalPages > 1">
                    <small class="text-muted">Trang {{ currentPage + 1 }}/{{ totalPages }}</small>
                    <nav>
                        <ul class="pagination pagination-sm mb-0">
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
        </div>

        <!-- ========== MODAL CHI TIẾT ========== -->
        <div v-if="showDetail && selectedOrder" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <div>
                            <h5 class="modal-title fw-bold">
                                Đơn hàng #{{ selectedOrder.orderCode }}
                            </h5>
                            <small class="text-muted">{{ formatDate(selectedOrder.createdAt) }}</small>
                        </div>
                        <button class="btn-close" @click="showDetail = false"></button>
                    </div>
                    <div class="modal-body">

                        <!-- Thông tin khách -->
                        <div class="row g-3 mb-3">
                            <div class="col-md-6">
                                <div class="card bg-light border-0 p-3">
                                    <h6 class="fw-bold mb-2">👤 Thông tin khách hàng</h6>
                                    <p class="mb-1 small"><strong>Tên:</strong> {{ selectedOrder.customerName }}</p>
                                    <p class="mb-1 small"><strong>SĐT:</strong> {{ selectedOrder.customerPhone }}</p>
                                    <p class="mb-1 small"><strong>Email:</strong> {{ selectedOrder.customerEmail || '—'
                                        }}</p>
                                    <p class="mb-0 small"><strong>Địa chỉ:</strong> {{ selectedOrder.shippingAddress }}
                                    </p>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <div class="card bg-light border-0 p-3">
                                    <h6 class="fw-bold mb-2">💳 Thanh toán & Vận chuyển</h6>
                                    <p class="mb-1 small"><strong>Thanh toán:</strong> {{ paymentLabel(selectedOrder.paymentMethod) }}</p>
                                    <p class="mb-1 small"><strong>Vận chuyển:</strong>
                                        <span class="badge ms-1" :class="selectedOrder.shippingMethod === 'EXPRESS' ? 'bg-warning text-dark' : 'bg-secondary'">
                                            {{ selectedOrder.shippingMethod === 'EXPRESS' ? '⚡ Hỏa tốc' : '📦 Tiêu chuẩn' }}
                                        </span>
                                    </p>
                                    <hr class="my-2">
                                    <p class="mb-1 small"><strong>Tạm tính:</strong> {{ formatPrice(selectedOrder.subtotal) }}</p>
                                    <p class="mb-1 small"><strong>Phí vận chuyển:</strong> {{ formatPrice(selectedOrder.shippingFee) }}</p>
                                    <p v-if="totalWarrantyFee(selectedOrder) > 0" class="mb-1 small">
                                        <strong>Phí bảo hành:</strong> {{ formatPrice(totalWarrantyFee(selectedOrder)) }}
                                    </p>
                                    <p v-if="selectedOrder.discountAmount > 0" class="mb-1 small text-success">
                                        <strong>Giảm giá:</strong> -{{ formatPrice(selectedOrder.discountAmount) }}
                                        <span v-if="selectedOrder.couponCode">({{ selectedOrder.couponCode }})</span>
                                    </p>
                                    <p class="mb-0 small fw-bold text-danger">
                                        <strong>Tổng thanh toán:</strong> {{ formatPrice(selectedOrder.finalAmount) }}
                                    </p>
                                </div>
                            </div>
                        </div>

                        <!-- Danh sách sản phẩm -->
                        <h6 class="fw-bold mb-2">🛒 Sản phẩm</h6>
                        <table class="table table-sm align-middle mb-3">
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
                                <tr v-for="item in selectedOrder.items" :key="item.id">
                                    <td>
                                        <div class="d-flex align-items-center gap-2">
                                            <img :src="item.thumbnail || 'https://placehold.co/40x30'"
                                                style="width:40px;height:30px;object-fit:cover" class="rounded">
                                            <div>
                                                <span class="small fw-bold">{{ item.laptopName }}</span>
                                                <div class="text-muted" style="font-size:0.72rem">
                                                    🛡️ BH {{ item.warrantyMonths || 6 }} tháng
                                                    <span v-if="item.warrantyFee > 0" class="text-primary">(+{{ formatPrice(item.warrantyFee) }})</span>
                                                </div>
                                            </div>
                                        </div>
                                    </td>
                                    <td class="small text-muted">{{ item.variantInfo }}</td>
                                    <td class="small">{{ formatPrice(item.price) }}</td>
                                    <td class="small">{{ item.quantity }}</td>
                                    <td class="small fw-bold">{{ formatPrice(item.subtotal || item.price * item.quantity) }}</td>
                                </tr>
                            </tbody>
                        </table>

                        <!-- Ghi chú -->
                        <div v-if="selectedOrder.note" class="alert alert-warning py-2 small mb-3">
                            <strong>Ghi chú:</strong> {{ selectedOrder.note }}
                        </div>

                        <!-- Cập nhật trạng thái -->
                        <div class="card border-primary border-opacity-25 p-3">
                            <h6 class="fw-bold mb-3">🔄 Cập nhật trạng thái</h6>

                            <!-- Flow trạng thái -->
                            <div class="d-flex align-items-center gap-1 mb-3 flex-wrap">
                                <template v-for="(s, idx) in statusFlow" :key="s.value">
                                    <div class="text-center" style="min-width:80px">
                                        <div class="rounded-circle d-inline-flex align-items-center justify-content-center mb-1"
                                            style="width:36px;height:36px"
                                            :class="stepClass(s.value, selectedOrder.status)">
                                            {{ s.icon }}
                                        </div>
                                        <div class="small" style="font-size:0.7rem">{{ s.label }}</div>
                                    </div>
                                    <div v-if="idx < statusFlow.length - 1" class="flex-grow-1 border-top border-2"
                                        :class="isPast(s.value, selectedOrder.status) ? 'border-success' : 'border-secondary'">
                                    </div>
                                </template>
                            </div>

                            <div v-if="selectedOrder.status !== 'CANCELLED'" class="d-flex gap-2 flex-wrap">
                                <button v-for="s in nextStatuses(selectedOrder.status)" :key="s.value"
                                    class="btn btn-sm" :class="s.btnClass"
                                    @click="updateStatus(selectedOrder, s.value)">
                                    {{ s.icon }} {{ s.action }}
                                </button>
                                <button
                                    v-if="selectedOrder.status !== 'DELIVERED' && selectedOrder.status !== 'SHIPPING'"
                                    class="btn btn-sm btn-outline-danger ms-auto"
                                    @click="openCancelModal(selectedOrder)">
                                    ✕ Huỷ đơn
                                </button>
                            </div>
                            <div v-else class="text-danger small">
                                <strong>Lý do huỷ:</strong> {{ selectedOrder.cancelReason || 'Không có' }}
                            </div>
                        </div>
                    </div>

                    <div class="modal-footer">
                        <button class="btn btn-outline-secondary btn-sm" @click="printOrder">
                            🖨️ In đơn hàng
                        </button>
                        <button class="btn btn-secondary" @click="showDetail = false">Đóng</button>
                    </div>
                </div>
            </div>
        </div>

        <!-- ========== MODAL HUỶ ĐƠN ========== -->
        <div v-if="showCancelModal" class="modal d-block" style="background:rgba(0,0,0,0.6)">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content border-0">
                    <div class="modal-header bg-danger text-white">
                        <h5 class="modal-title fw-bold">Huỷ đơn hàng</h5>
                        <button class="btn-close btn-close-white" @click="showCancelModal = false"></button>
                    </div>
                    <div class="modal-body">
                        <p class="text-muted small mb-3">
                            Bạn đang huỷ đơn <strong>#{{ cancelTarget?.orderCode }}</strong>.
                            Hành động này không thể hoàn tác.
                        </p>
                        <label class="form-label fw-bold">Lý do huỷ *</label>
                        <textarea v-model="cancelReason" class="form-control" rows="3"
                            placeholder="Nhập lý do huỷ đơn..."></textarea>
                        <div v-if="cancelError" class="text-danger small mt-1">{{ cancelError }}</div>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" @click="showCancelModal = false">Bỏ qua</button>
                        <button class="btn btn-danger" @click="confirmCancel" :disabled="cancelling">
                            <span v-if="cancelling" class="spinner-border spinner-border-sm me-1"></span>
                            Xác nhận huỷ
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- ========== PRINT AREA ========== -->
        <div id="printArea" style="display:none">
            <div v-if="selectedOrder" style="font-family:Arial;padding:20px;max-width:600px">
                <h2 style="text-align:center">HÓA ĐƠN BÁN HÀNG</h2>
                <p style="text-align:center;color:#666">Mã đơn: #{{ selectedOrder.orderCode }}</p>
                <hr>
                <p><strong>Khách hàng:</strong> {{ selectedOrder.customerName }}</p>
                <p><strong>SĐT:</strong> {{ selectedOrder.customerPhone }}</p>
                <p><strong>Địa chỉ:</strong> {{ selectedOrder.shippingAddress }}</p>
                <p><strong>Ngày đặt:</strong> {{ formatDate(selectedOrder.createdAt) }}</p>
                <hr>
                <table style="width:100%;border-collapse:collapse">
                    <thead>
                        <tr style="background:#f5f5f5">
                            <th style="padding:8px;border:1px solid #ddd;text-align:left">Sản phẩm</th>
                            <th style="padding:8px;border:1px solid #ddd">SL</th>
                            <th style="padding:8px;border:1px solid #ddd">Đơn giá</th>
                            <th style="padding:8px;border:1px solid #ddd">T.Tiền</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="item in selectedOrder.items" :key="item.id">
                            <td style="padding:8px;border:1px solid #ddd">
                                {{ item.laptopName }}<br>
                                <small style="color:#666">{{ item.variantInfo }}</small>
                            </td>
                            <td style="padding:8px;border:1px solid #ddd;text-align:center">{{ item.quantity }}</td>
                            <td style="padding:8px;border:1px solid #ddd;text-align:right">{{ formatPrice(item.price) }}
                            </td>
                            <td style="padding:8px;border:1px solid #ddd;text-align:right">{{ formatPrice(item.price *
                                item.quantity) }}</td>
                        </tr>
                    </tbody>
                </table>
                <hr>
                <p style="text-align:right"><strong>Tổng hàng:</strong> {{ formatPrice(selectedOrder.totalAmount) }}</p>
                <p v-if="selectedOrder.discountAmount > 0" style="text-align:right;color:green">
                    <strong>Giảm giá:</strong> -{{ formatPrice(selectedOrder.discountAmount) }}
                </p>
                <p style="text-align:right;font-size:1.2em;color:red">
                    <strong>Thanh toán:</strong> {{ formatPrice(selectedOrder.finalAmount) }}
                </p>
                <p><strong>Phương thức:</strong> {{ selectedOrder.paymentMethod }}</p>
                <hr>
                <p style="text-align:center;color:#666;font-size:0.9em">Cảm ơn quý khách!</p>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api/axios'

const orders = ref([])
const loading = ref(false)
const keyword = ref('')
const filterStatus = ref('')
const filterChannel = ref('')
const filterShipping = ref('')
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const statusCount = ref({})

const showDetail = ref(false)
const showCancelModal = ref(false)
const selectedOrder = ref(null)
const cancelTarget = ref(null)
const cancelReason = ref('')
const cancelError = ref('')
const cancelling = ref(false)

const statuses = [
    { value: 'PENDING', label: 'Chờ xác nhận', icon: '🕐' },
    { value: 'CONFIRMED', label: 'Đã xác nhận', icon: '✅' },
    { value: 'SHIPPING', label: 'Đang giao', icon: '🚚' },
    { value: 'DELIVERED', label: 'Đã giao', icon: '📦' },
    { value: 'CANCELLED', label: 'Đã huỷ', icon: '❌' },
]

const statusFlow = statuses.filter(s => s.value !== 'CANCELLED')

const nextStatusMap = {
    'PENDING': [{ value: 'CONFIRMED', label: 'Xác nhận', action: 'Xác nhận đơn', icon: '✅', btnClass: 'btn-success' }],
    'CONFIRMED': [{ value: 'SHIPPING', label: 'Giao hàng', action: 'Bắt đầu giao', icon: '🚚', btnClass: 'btn-primary' }],
    'SHIPPING': [{ value: 'DELIVERED', label: 'Đã giao', action: 'Xác nhận đã giao', icon: '📦', btnClass: 'btn-info' }],
    'DELIVERED': [],
    'CANCELLED': [],
}

onMounted(async () => {
    await fetchOrders()
    await fetchStatusCount()
})

async function fetchOrders() {
    loading.value = true
    try {
        const params = { page: currentPage.value, size: 10 }
        if (keyword.value) params.keyword = keyword.value
        if (filterStatus.value) params.status = filterStatus.value
        if (filterChannel.value) params.channel = filterChannel.value
        if (filterShipping.value) params.shippingMethod = filterShipping.value
        const res = await api.get('/orders/admin', { params })
        const data = res.data.data
        orders.value = data.content || []
        totalPages.value = data.totalPages || 0
        totalElements.value = data.totalElements || 0
    } catch (e) { console.error(e) }
    finally { loading.value = false }
}

async function fetchStatusCount() {
    try {
        const res = await api.get('/orders/admin/count-by-status')
        statusCount.value = res.data.data || {}
    } catch (e) { console.error(e) }
}

async function viewDetail(order) {
    try {
        const res = await api.get('/orders/admin/' + order.id)
        selectedOrder.value = res.data.data
        showDetail.value = true
    } catch (e) { alert('Lỗi tải chi tiết đơn hàng') }
}

async function updateStatus(order, newStatus) {
    try {
        await api.patch('/orders/' + order.id + '/status', { status: newStatus })
        order.status = newStatus
        selectedOrder.value.status = newStatus
        await fetchStatusCount()
        await fetchOrders()
    } catch (e) {
        alert(e.response?.data?.message || 'Lỗi cập nhật trạng thái')
    }
}

function openCancelModal(order) {
    cancelTarget.value = order
    cancelReason.value = ''
    cancelError.value = ''
    showCancelModal.value = true
}

async function confirmCancel() {
    if (!cancelReason.value.trim()) {
        cancelError.value = 'Vui lòng nhập lý do huỷ'
        return
    }
    cancelling.value = true
    try {
        await api.patch('/orders/' + cancelTarget.value.id + '/cancel', {
            reason: cancelReason.value
        })
        showCancelModal.value = false
        showDetail.value = false
        await fetchOrders()
        await fetchStatusCount()
    } catch (e) {
        cancelError.value = e.response?.data?.message || 'Lỗi huỷ đơn hàng'
    } finally { cancelling.value = false }
}

function filterByStatus(status) {
    filterStatus.value = filterStatus.value === status ? '' : status
    currentPage.value = 0
    fetchOrders()
}

function printOrder() {
    const el = document.getElementById('printArea')
    if (!el) return
    const win = window.open('', '_blank')
    win.document.write('<html><body>' + el.innerHTML + '</body></html>')
    win.document.close()
    win.print()
}

function nextStatuses(status) {
    return nextStatusMap[status] || []
}

function stepClass(stepValue, currentStatus) {
    const order = ['PENDING', 'CONFIRMED', 'SHIPPING', 'DELIVERED']
    const stepIdx = order.indexOf(stepValue)
    const currentIdx = order.indexOf(currentStatus)
    if (stepIdx < currentIdx) return 'bg-success text-white'
    if (stepIdx === currentIdx) return 'bg-primary text-white'
    return 'bg-light text-muted border'
}

function isPast(stepValue, currentStatus) {
    const order = ['PENDING', 'CONFIRMED', 'SHIPPING', 'DELIVERED']
    return order.indexOf(stepValue) < order.indexOf(currentStatus)
}

function goToPage(page) {
    if (page < 0 || page >= totalPages.value) return
    currentPage.value = page
    fetchOrders()
}

function statusLabel(s) {
    return statuses.find(x => x.value === s)?.label || s
}

function statusBadge(s) {
    const map = {
        PENDING: 'bg-warning text-dark',
        CONFIRMED: 'bg-primary',
        SHIPPING: 'bg-info text-dark',
        DELIVERED: 'bg-success',
        CANCELLED: 'bg-danger',
    }
    return map[s] || 'bg-secondary'
}

function paymentLabel(m) {
    return { COD: '💵 Tiền mặt (COD)', BANK_TRANSFER: '🏦 Chuyển khoản', VNPAY: '💳 VNPay', MOMO: '🟣 MoMo' }[m] || m
}

function totalWarrantyFee(order) {
    if (!order?.items) return 0
    return order.items.reduce((sum, item) => sum + (item.warrantyFee || 0), 0)
}

function paymentBadge(method) {
    if (method === 'COD') return 'bg-secondary'
    if (method === 'BANK_TRANSFER') return 'bg-primary'
    if (method === 'VNPAY') return 'bg-danger'
    if (method === 'MOMO') return 'bg-danger'
    return 'bg-secondary'
}

function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p)
}

function formatDate(d) {
    return new Date(d).toLocaleDateString('vi-VN', {
        day: '2-digit', month: '2-digit', year: 'numeric',
        hour: '2-digit', minute: '2-digit'
    })
}
</script>