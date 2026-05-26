<!-- src/views/admin/AdminReturns.vue -->
<template>
    <div>
        <!-- Filters -->
        <div class="d-flex gap-3 align-items-center mb-4 flex-wrap">
            <div class="d-flex gap-2">
                <button v-for="s in statuses" :key="s.value" class="btn btn-sm"
                    :class="filter === s.value ? 'btn-primary' : 'btn-outline-secondary'"
                    @click="setFilter(s.value)">
                    {{ s.label }}
                </button>
            </div>
        </div>

        <!-- Loading -->
        <div v-if="loading" class="text-center py-5">
            <div class="spinner-border text-primary"></div>
        </div>

        <!-- Empty -->
        <div v-else-if="returns.length === 0" class="text-center py-5 text-muted">
            Không có yêu cầu trả hàng nào
        </div>

        <!-- Table -->
        <div v-else class="card border-0 shadow-sm">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>Mã đơn</th>
                            <th>Khách hàng</th>
                            <th>Lý do</th>
                            <th>Hoàn tiền</th>
                            <th>Trạng thái</th>
                            <th>Ngày tạo</th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="r in returns" :key="r.id">
                            <td class="fw-bold text-primary font-monospace">{{ r.orderCode }}</td>
                            <td>
                                <div>{{ r.userName }}</div>
                                <small class="text-muted">{{ r.userPhone }}</small>
                            </td>
                            <td>
                                <div class="small">{{ r.reason }}</div>
                                <small v-if="r.description" class="text-muted">{{ truncate(r.description) }}</small>
                            </td>
                            <td class="text-danger fw-bold">{{ formatPrice(r.refundAmount || r.orderTotal) }}</td>
                            <td>
                                <span class="badge" :class="statusBadge(r.status)">{{ statusLabel(r.status) }}</span>
                            </td>
                            <td class="small text-muted">{{ formatDate(r.createdAt) }}</td>
                            <td>
                                <button class="btn btn-sm btn-outline-primary" @click="openDetail(r)">Chi tiết</button>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Pagination -->
        <nav v-if="totalPages > 1" class="mt-3">
            <ul class="pagination justify-content-center">
                <li class="page-item" :class="{ disabled: page === 0 }">
                    <button class="page-link" @click="goToPage(page - 1)">«</button>
                </li>
                <li v-for="p in totalPages" :key="p" class="page-item" :class="{ active: page === p - 1 }">
                    <button class="page-link" @click="goToPage(p - 1)">{{ p }}</button>
                </li>
                <li class="page-item" :class="{ disabled: page === totalPages - 1 }">
                    <button class="page-link" @click="goToPage(page + 1)">»</button>
                </li>
            </ul>
        </nav>

        <!-- Detail Modal -->
        <div v-if="selected" class="modal fade show d-block" tabindex="-1"
            style="background:rgba(0,0,0,0.5)" @click.self="selected = null">
            <div class="modal-dialog modal-dialog-centered modal-lg">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">Chi tiết yêu cầu trả hàng — {{ selected.orderCode }}</h5>
                        <button class="btn-close" @click="selected = null"></button>
                    </div>
                    <div class="modal-body">
                        <div class="row g-3 mb-3">
                            <div class="col-md-6">
                                <p class="mb-1"><strong>Khách hàng:</strong> {{ selected.userName }}</p>
                                <p class="mb-1"><strong>SĐT:</strong> {{ selected.userPhone }}</p>
                                <p class="mb-1"><strong>Lý do:</strong> {{ selected.reason }}</p>
                                <p class="mb-0"><strong>Mô tả:</strong> {{ selected.description || '—' }}</p>
                            </div>
                            <div class="col-md-6">
                                <p class="mb-1"><strong>Ngân hàng:</strong> {{ selected.bankName || '—' }}</p>
                                <p class="mb-1"><strong>STK:</strong> {{ selected.bankAccountNumber || '—' }}</p>
                                <p class="mb-1"><strong>Tên TK:</strong> {{ selected.bankAccountName || '—' }}</p>
                                <p class="mb-0"><strong>Hoàn tiền:</strong>
                                    <span class="text-danger fw-bold">{{ formatPrice(selected.refundAmount || selected.orderTotal) }}</span>
                                </p>
                            </div>
                        </div>

                        <div v-if="selected.returnImageUrl" class="mb-3">
                            <p class="fw-semibold mb-1">Ảnh máy hoàn trả:</p>
                            <img :src="selected.returnImageUrl" class="img-thumbnail" style="max-height:200px">
                        </div>

                        <div v-if="selected.note" class="alert alert-secondary py-2 small mb-3">
                            <strong>Ghi chú staff:</strong> {{ selected.note }}
                        </div>

                        <!-- Status update -->
                        <div v-if="selected.status === 'PENDING' || selected.status === 'PROCESSING'"
                            class="border-top pt-3">
                            <p class="fw-semibold mb-2">Cập nhật trạng thái:</p>
                            <div class="mb-2">
                                <textarea v-model="staffNote" class="form-control form-control-sm" rows="2"
                                    placeholder="Ghi chú (tùy chọn)..."></textarea>
                            </div>
                            <div class="d-flex gap-2">
                                <button class="btn btn-sm btn-warning" @click="updateStatus('PROCESSING')"
                                    :disabled="updating">Đang xử lý</button>
                                <button class="btn btn-sm btn-success" @click="updateStatus('APPROVED')"
                                    :disabled="updating">Chấp nhận & Hoàn tiền</button>
                                <button class="btn btn-sm btn-danger" @click="updateStatus('REJECTED')"
                                    :disabled="updating">Từ chối</button>
                            </div>
                            <div v-if="updateError" class="text-danger small mt-1">{{ updateError }}</div>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" @click="selected = null">Đóng</button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api/axios'

const returns = ref([])
const loading = ref(false)
const page = ref(0)
const totalPages = ref(0)
const filter = ref(null)
const selected = ref(null)
const staffNote = ref('')
const updating = ref(false)
const updateError = ref('')

const statuses = [
    { value: null, label: 'Tất cả' },
    { value: 'PENDING', label: 'Chờ xử lý' },
    { value: 'PROCESSING', label: 'Đang xử lý' },
    { value: 'APPROVED', label: 'Đã chấp nhận' },
    { value: 'REJECTED', label: 'Từ chối' },
]

onMounted(fetchReturns)

async function fetchReturns() {
    loading.value = true
    try {
        const params = new URLSearchParams({ page: page.value, size: 20 })
        if (filter.value) params.append('status', filter.value)
        const res = await api.get(`/returns/admin?${params}`)
        const data = res.data.data
        returns.value = data.content || []
        totalPages.value = data.totalPages || 0
    } catch (e) { console.error(e) }
    finally { loading.value = false }
}

function setFilter(val) {
    filter.value = val
    page.value = 0
    fetchReturns()
}

function goToPage(p) {
    if (p < 0 || p >= totalPages.value) return
    page.value = p
    fetchReturns()
}

function openDetail(r) {
    selected.value = r
    staffNote.value = ''
    updateError.value = ''
}

async function updateStatus(status) {
    updating.value = true
    updateError.value = ''
    try {
        const res = await api.patch(`/returns/${selected.value.id}/status`, {
            status,
            note: staffNote.value || null
        })
        selected.value = res.data.data
        await fetchReturns()
    } catch (e) {
        updateError.value = e.response?.data?.message || 'Lỗi cập nhật'
    } finally {
        updating.value = false
    }
}

function truncate(str, len = 60) {
    return str && str.length > len ? str.slice(0, len) + '...' : str
}

function statusLabel(s) {
    return { PENDING: 'Chờ xử lý', PROCESSING: 'Đang xử lý', APPROVED: 'Đã chấp nhận', REJECTED: 'Từ chối' }[s] || s
}

function statusBadge(s) {
    return { PENDING: 'bg-warning text-dark', PROCESSING: 'bg-info text-dark', APPROVED: 'bg-success', REJECTED: 'bg-danger' }[s] || 'bg-secondary'
}

function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0)
}

function formatDate(d) {
    return new Date(d).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
}
</script>
