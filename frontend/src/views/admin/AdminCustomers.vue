<!-- src/views/admin/AdminCustomers.vue -->
<template>
    <div>
        <!-- Toolbar -->
        <div class="card border-0 shadow-sm p-3 mb-3">
            <div class="d-flex gap-2 flex-wrap justify-content-between align-items-center">
                <div class="d-flex gap-2 flex-wrap align-items-center">
                    <input v-model="keyword" class="form-control form-control-sm" style="width:260px"
                        placeholder="🔍 Tìm theo tên, email, SĐT..." @input="onSearch">
                    <span class="text-muted small">Tổng: <strong>{{ totalElements }}</strong> khách hàng</span>
                </div>
                <div class="d-flex gap-2">
                    <select v-model="filterStatus" class="form-select form-select-sm" style="width:140px"
                        @change="fetchCustomers">
                        <option value="">Tất cả</option>
                        <option value="active">Đang hoạt động</option>
                        <option value="blocked">Đã khoá</option>
                    </select>
                </div>
            </div>
        </div>

        <!-- Table -->
        <div class="card border-0 shadow-sm">
            <div class="card-body p-0">
                <div v-if="loading" class="text-center py-5">
                    <div class="spinner-border text-primary"></div>
                </div>
                <div v-else class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>Khách hàng</th>
                                <th>Liên hệ</th>
                                <th>Đăng ký qua</th>
                                <th>Ngày tham gia</th>
                                <th class="text-center">Đơn hàng</th>
                                <th class="text-end">Tổng chi tiêu</th>
                                <th class="text-center">Trạng thái</th>
                                <th class="text-center">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="c in customers" :key="c.id">
                                <!-- Khách hàng -->
                                <td>
                                    <div class="d-flex align-items-center gap-2">
                                        <div class="cust-avatar">
                                            <img v-if="c.avatarUrl"
                                                :src="c.avatarUrl"
                                                class="rounded-circle"
                                                style="width:36px;height:36px;object-fit:cover">
                                            <div v-else class="cust-avatar-initials">
                                                {{ (c.fullName || c.email || '?').charAt(0).toUpperCase() }}
                                            </div>
                                        </div>
                                        <div>
                                            <div class="fw-semibold small">{{ c.fullName || '(chưa đặt tên)' }}</div>
                                            <div class="text-muted" style="font-size:0.75rem">{{ c.email }}</div>
                                        </div>
                                    </div>
                                </td>
                                <!-- Liên hệ -->
                                <td class="small">{{ c.phone || '—' }}</td>
                                <!-- Provider -->
                                <td>
                                    <span class="badge bg-light text-dark border small">
                                        {{ c.provider === 'GOOGLE' ? '🔵 Google' : '📧 Email' }}
                                    </span>
                                </td>
                                <!-- Ngày tham gia -->
                                <td class="small text-muted">{{ formatDate(c.createdAt) }}</td>
                                <!-- Đơn hàng -->
                                <td class="text-center">
                                    <button class="btn btn-sm btn-outline-primary py-0 px-2"
                                        @click="viewOrders(c)">
                                        {{ c.totalOrders || 0 }}
                                    </button>
                                </td>
                                <!-- Tổng chi tiêu -->
                                <td class="text-end">
                                    <span v-if="c.totalSpent > 0" class="fw-semibold text-danger small">
                                        {{ formatPrice(c.totalSpent) }}
                                    </span>
                                    <span v-else class="text-muted small">—</span>
                                </td>
                                <!-- Trạng thái -->
                                <td class="text-center">
                                    <span class="badge" :class="c.isActive ? 'bg-success' : 'bg-secondary'">
                                        {{ c.isActive ? 'Hoạt động' : 'Đã khoá' }}
                                    </span>
                                </td>
                                <!-- Thao tác -->
                                <td class="text-center">
                                    <div class="d-flex gap-1 justify-content-center">
                                        <button class="btn btn-sm"
                                            :class="c.isActive ? 'btn-outline-warning' : 'btn-outline-success'"
                                            :title="c.isActive ? 'Khoá tài khoản' : 'Mở khoá'"
                                            @click="toggleActive(c)">
                                            {{ c.isActive ? '🔒' : '🔓' }}
                                        </button>
                                        <button class="btn btn-sm btn-outline-danger"
                                            title="Xoá tài khoản"
                                            @click="deleteCustomer(c)">
                                            🗑
                                        </button>
                                    </div>
                                </td>
                            </tr>
                            <tr v-if="customers.length === 0">
                                <td colspan="8" class="text-center text-muted py-5">
                                    <div class="fs-3 mb-2">👤</div>
                                    Không tìm thấy khách hàng nào
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <!-- Pagination -->
                <div v-if="totalPages > 1" class="p-3 border-top d-flex justify-content-between align-items-center">
                    <small class="text-muted">
                        Trang {{ currentPage + 1 }} / {{ totalPages }}
                    </small>
                    <nav>
                        <ul class="pagination pagination-sm mb-0">
                            <li class="page-item" :class="{ disabled: currentPage === 0 }">
                                <button class="page-link" @click="goToPage(currentPage - 1)">«</button>
                            </li>
                            <li v-for="p in visiblePages" :key="p" class="page-item"
                                :class="{ active: currentPage === p }">
                                <button class="page-link" @click="goToPage(p)">{{ p + 1 }}</button>
                            </li>
                            <li class="page-item" :class="{ disabled: currentPage === totalPages - 1 }">
                                <button class="page-link" @click="goToPage(currentPage + 1)">»</button>
                            </li>
                        </ul>
                    </nav>
                </div>
            </div>
        </div>

        <!-- Modal: Lịch sử đơn hàng -->
        <div v-if="showOrderModal" class="modal-backdrop-custom" @click.self="showOrderModal = false">
            <div class="modal-box">
                <div class="modal-box-header">
                    <div>
                        <div class="fw-bold">📦 Đơn hàng của {{ selectedCustomer?.fullName }}</div>
                        <div class="text-muted small">{{ selectedCustomer?.email }}</div>
                    </div>
                    <button class="btn-close" @click="showOrderModal = false"></button>
                </div>
                <div class="modal-box-body">
                    <div v-if="loadingOrders" class="text-center py-4">
                        <div class="spinner-border spinner-border-sm text-primary"></div>
                    </div>
                    <div v-else-if="customerOrders.length === 0" class="text-center text-muted py-4">
                        Chưa có đơn hàng nào
                    </div>
                    <table v-else class="table table-sm align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>Mã đơn</th>
                                <th>Ngày đặt</th>
                                <th>Tổng tiền</th>
                                <th>Trạng thái</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="o in customerOrders" :key="o.id">
                                <td class="font-monospace small fw-bold text-primary">{{ o.orderCode }}</td>
                                <td class="small text-muted">{{ formatDate(o.createdAt) }}</td>
                                <td class="small fw-bold text-danger">{{ formatPrice(o.total || o.finalAmount) }}</td>
                                <td>
                                    <span class="badge small" :class="statusBadge(o.status)">
                                        {{ statusLabel(o.status) }}
                                    </span>
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '../../api/axios'

const customers = ref([])
const loading = ref(false)
const keyword = ref('')
const filterStatus = ref('')
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const PAGE_SIZE = 15

let searchTimer = null

const visiblePages = computed(() => {
    const pages = []
    const start = Math.max(0, currentPage.value - 2)
    const end = Math.min(totalPages.value - 1, currentPage.value + 2)
    for (let i = start; i <= end; i++) pages.push(i)
    return pages
})

// ===== Fetch =====
async function fetchCustomers() {
    loading.value = true
    try {
        const params = { page: currentPage.value, size: PAGE_SIZE }
        if (keyword.value.trim()) params.keyword = keyword.value.trim()
        const res = await api.get('/users/customers', { params })
        const data = res.data.data
        let list = data.content || []
        if (filterStatus.value === 'active') list = list.filter(c => c.isActive)
        else if (filterStatus.value === 'blocked') list = list.filter(c => !c.isActive)
        customers.value = list
        totalPages.value = data.totalPages
        totalElements.value = data.totalElements
    } catch (e) { console.error(e) }
    finally { loading.value = false }
}

function onSearch() {
    clearTimeout(searchTimer)
    currentPage.value = 0
    searchTimer = setTimeout(fetchCustomers, 300)
}

function goToPage(p) {
    if (p < 0 || p >= totalPages.value) return
    currentPage.value = p
    fetchCustomers()
}

// ===== Actions =====
async function toggleActive(c) {
    const action = c.isActive ? 'khoá' : 'mở khoá'
    if (!confirm(`${action.charAt(0).toUpperCase() + action.slice(1)} tài khoản ${c.email}?`)) return
    try {
        await api.patch(`/users/${c.id}/active`)
        c.isActive = !c.isActive
    } catch (e) { alert(e.response?.data?.message || 'Lỗi') }
}

async function deleteCustomer(c) {
    if (!confirm(`Xoá vĩnh viễn tài khoản ${c.email}? Hành động này không thể hoàn tác.`)) return
    try {
        await api.delete(`/users/${c.id}`)
        await fetchCustomers()
    } catch (e) { alert(e.response?.data?.message || 'Lỗi xoá') }
}

// ===== Orders modal =====
const showOrderModal = ref(false)
const selectedCustomer = ref(null)
const customerOrders = ref([])
const loadingOrders = ref(false)

async function viewOrders(c) {
    selectedCustomer.value = c
    showOrderModal.value = true
    loadingOrders.value = true
    customerOrders.value = []
    try {
        const res = await api.get('/orders', { params: { userId: c.id, page: 0, size: 50 } })
        customerOrders.value = res.data.data?.content || []
    } catch { customerOrders.value = [] }
    finally { loadingOrders.value = false }
}

// ===== Helpers =====
function formatDate(d) {
    if (!d) return '—'
    return new Date(d).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
}

function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0)
}

const STATUS_MAP = {
    PENDING:    { label: 'Chờ xử lý',   cls: 'bg-warning text-dark' },
    CONFIRMED:  { label: 'Đã xác nhận', cls: 'bg-info text-dark' },
    SHIPPING:   { label: 'Đang giao',   cls: 'bg-primary' },
    DELIVERED:  { label: 'Đã giao',     cls: 'bg-success' },
    CANCELLED:  { label: 'Đã huỷ',      cls: 'bg-danger' },
    RETURNED:   { label: 'Đã trả',      cls: 'bg-secondary' },
    DRAFT:      { label: 'Nháp',        cls: 'bg-light text-dark' },
}
function statusLabel(s) { return STATUS_MAP[s]?.label || s }
function statusBadge(s) { return STATUS_MAP[s]?.cls || 'bg-secondary' }

onMounted(fetchCustomers)
</script>

<style scoped>
.cust-avatar { flex-shrink: 0; }

.cust-avatar-initials {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    background: linear-gradient(135deg, #0d6efd, #6f42c1);
    color: white;
    font-size: 0.85rem;
    font-weight: 700;
    display: flex;
    align-items: center;
    justify-content: center;
}

.modal-backdrop-custom {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, .5);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 1050;
}

.modal-box {
    background: white;
    border-radius: 12px;
    width: 680px;
    max-width: 95vw;
    max-height: 80vh;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    box-shadow: 0 20px 60px rgba(0,0,0,.2);
}

.modal-box-header {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    padding: 16px 20px;
    border-bottom: 1px solid #e2e8f0;
}

.modal-box-body {
    flex: 1;
    overflow-y: auto;
    padding: 0;
}
</style>
