<!-- src/views/ReturnsView.vue -->
<template>
    <div class="container py-4" style="max-width: 860px">
        <div class="d-flex align-items-center gap-3 mb-4">
            <button class="btn btn-outline-secondary btn-sm" @click="$router.push('/orders')">← Đơn hàng</button>
            <h4 class="fw-bold mb-0">🔄 Yêu cầu trả hàng</h4>
        </div>

        <div v-if="loading" class="text-center py-5">
            <div class="spinner-border text-primary"></div>
        </div>

        <div v-else-if="returns.length === 0" class="text-center py-5">
            <div class="fs-1 mb-2">📭</div>
            <h5 class="text-muted">Bạn chưa có yêu cầu trả hàng nào</h5>
            <RouterLink to="/orders" class="btn btn-primary mt-3">Xem đơn hàng</RouterLink>
        </div>

        <div v-else>
            <div v-for="ret in returns" :key="ret.id" class="card border-0 shadow-sm mb-3">
                <div class="card-body p-4">

                    <!-- Header -->
                    <div class="d-flex justify-content-between align-items-start flex-wrap gap-2 mb-3">
                        <div>
                            <span class="text-muted small">Yêu cầu trả cho đơn</span>
                            <RouterLink :to="`/orders/${ret.orderCode}`"
                                class="fw-bold text-primary ms-1 font-monospace text-decoration-none">
                                #{{ ret.orderCode }}
                            </RouterLink>
                            <div class="text-muted small mt-1">
                                Gửi lúc {{ formatDateTime(ret.createdAt) }}
                            </div>
                        </div>
                        <span class="badge fs-6 px-3 py-2" :class="statusBadge(ret.status)">
                            {{ statusIcon(ret.status) }} {{ statusLabel(ret.status) }}
                        </span>
                    </div>

                    <!-- Progress steps -->
                    <div class="return-progress mb-3">
                        <div v-for="(step, i) in progressSteps" :key="step.key"
                            class="progress-step"
                            :class="{ done: isStepDone(ret.status, step.key), rejected: ret.status === 'REJECTED' && i === 0 }">
                            <div class="step-circle">
                                <span v-if="isStepDone(ret.status, step.key) && ret.status !== 'REJECTED'">✓</span>
                                <span v-else-if="ret.status === 'REJECTED' && step.key === 'REJECTED'">✕</span>
                                <span v-else>{{ i + 1 }}</span>
                            </div>
                            <div class="step-label">{{ step.label }}</div>
                        </div>
                        <div class="progress-line"></div>
                    </div>

                    <div class="row g-3">
                        <!-- Thông tin yêu cầu -->
                        <div class="col-md-7">
                            <div class="info-block">
                                <div class="info-row">
                                    <span class="info-key">Lý do</span>
                                    <span class="info-val fw-semibold">{{ ret.reason }}</span>
                                </div>
                                <div v-if="ret.description" class="info-row">
                                    <span class="info-key">Mô tả</span>
                                    <span class="info-val text-muted">{{ ret.description }}</span>
                                </div>
                                <div class="info-row">
                                    <span class="info-key">Số tiền hoàn</span>
                                    <span class="info-val text-danger fw-bold">{{ formatPrice(ret.refundAmount || ret.orderTotal) }}</span>
                                </div>
                                <div v-if="ret.bankName || ret.bankAccountNumber" class="info-row">
                                    <span class="info-key">Tài khoản nhận</span>
                                    <span class="info-val">
                                        {{ ret.bankName }} — {{ ret.bankAccountNumber }}
                                        <span v-if="ret.bankAccountName" class="text-muted">({{ ret.bankAccountName }})</span>
                                    </span>
                                </div>
                            </div>
                        </div>

                        <!-- Ảnh + Note admin -->
                        <div class="col-md-5">
                            <div v-if="ret.returnImageUrl" class="mb-2">
                                <p class="small text-muted mb-1 fw-semibold">Ảnh đính kèm</p>
                                <img :src="resolveUrl(ret.returnImageUrl)"
                                    class="img-thumbnail rounded" style="max-height: 120px; cursor:pointer"
                                    @click="zoomImg = resolveUrl(ret.returnImageUrl)">
                            </div>
                            <div v-if="ret.note" class="alert py-2 small mb-0"
                                :class="ret.status === 'REJECTED' ? 'alert-danger' : 'alert-info'">
                                <p class="fw-semibold mb-1">
                                    {{ ret.status === 'REJECTED' ? '❌ Lý do từ chối' : '📝 Ghi chú từ nhân viên' }}
                                </p>
                                <p class="mb-0">{{ ret.note }}</p>
                                <p v-if="ret.handledBy" class="mb-0 text-muted mt-1">— {{ ret.handledBy }}</p>
                            </div>
                            <div v-if="!ret.note && ret.status === 'PENDING'"
                                class="alert alert-warning py-2 small mb-0">
                                ⏳ Nhân viên đang xem xét yêu cầu của bạn. Vui lòng chờ 1–2 ngày làm việc.
                            </div>
                        </div>
                    </div>

                    <!-- Footer actions -->
                    <div class="mt-3 pt-3 border-top d-flex gap-2 flex-wrap">
                        <RouterLink :to="`/orders/${ret.orderCode}`"
                            class="btn btn-outline-primary btn-sm">
                            Xem đơn hàng
                        </RouterLink>
                        <a v-if="ret.returnImageUrl" :href="resolveUrl(ret.returnImageUrl)"
                            target="_blank" class="btn btn-outline-secondary btn-sm">
                            Xem ảnh đính kèm
                        </a>
                    </div>
                </div>
            </div>
        </div>

        <!-- Zoom image modal -->
        <div v-if="zoomImg" class="zoom-overlay" @click="zoomImg = null">
            <img :src="zoomImg" class="zoom-img">
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api/axios'

const returns = ref([])
const loading = ref(false)
const zoomImg = ref(null)

const BACKEND = import.meta.env.VITE_API_URL || 'http://localhost:8080'
function resolveUrl(url) {
    if (!url) return null
    if (url.startsWith('http')) return url
    return `${BACKEND}${url}`
}

const progressSteps = [
    { key: 'PENDING', label: 'Đã gửi yêu cầu' },
    { key: 'PROCESSING', label: 'Đang xử lý' },
    { key: 'APPROVED', label: 'Đã duyệt' },
]

function isStepDone(status, stepKey) {
    if (status === 'REJECTED') return false
    const order = ['PENDING', 'PROCESSING', 'APPROVED']
    return order.indexOf(status) >= order.indexOf(stepKey)
}

function statusLabel(s) {
    return { PENDING: 'Đang chờ duyệt', PROCESSING: 'Đang xử lý', APPROVED: 'Đã duyệt hoàn tiền', REJECTED: 'Từ chối' }[s] || s
}

function statusIcon(s) {
    return { PENDING: '⏳', PROCESSING: '🔄', APPROVED: '✅', REJECTED: '❌' }[s] || ''
}

function statusBadge(s) {
    return { PENDING: 'bg-warning text-dark', PROCESSING: 'bg-info text-dark', APPROVED: 'bg-success', REJECTED: 'bg-danger' }[s] || 'bg-secondary'
}

function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0)
}

function formatDateTime(d) {
    if (!d) return ''
    return new Date(d).toLocaleString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' })
}

onMounted(async () => {
    loading.value = true
    try {
        const res = await api.get('/returns/my')
        returns.value = res.data.data || []
    } catch (e) {
        console.error(e)
    } finally {
        loading.value = false
    }
})
</script>

<style scoped>
/* Progress steps */
.return-progress {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    position: relative;
    padding: 0 8px;
    margin-bottom: 8px;
}

.return-progress .progress-line {
    position: absolute;
    top: 15px;
    left: 12%;
    right: 12%;
    height: 2px;
    background: #e9ecef;
    z-index: 0;
}

.progress-step {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 6px;
    z-index: 1;
    width: 33%;
}

.step-circle {
    width: 30px;
    height: 30px;
    border-radius: 50%;
    background: #e9ecef;
    color: #adb5bd;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 13px;
    font-weight: 700;
    border: 2px solid #dee2e6;
    transition: all 0.3s;
}

.progress-step.done .step-circle {
    background: #198754;
    color: white;
    border-color: #198754;
}

.progress-step.rejected .step-circle {
    background: #dc3545;
    color: white;
    border-color: #dc3545;
}

.step-label {
    font-size: 11px;
    text-align: center;
    color: #6c757d;
    line-height: 1.3;
}

.progress-step.done .step-label {
    color: #198754;
    font-weight: 600;
}

/* Info block */
.info-block {
    background: #f8f9fa;
    border-radius: 10px;
    padding: 12px 16px;
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.info-row {
    display: flex;
    gap: 8px;
    font-size: 13.5px;
    align-items: flex-start;
}

.info-key {
    color: #6c757d;
    flex-shrink: 0;
    min-width: 110px;
}

.info-val {
    color: #212529;
}

/* Zoom overlay */
.zoom-overlay {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.8);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 2000;
    cursor: pointer;
}

.zoom-img {
    max-width: 90vw;
    max-height: 90vh;
    object-fit: contain;
    border-radius: 8px;
}
</style>
