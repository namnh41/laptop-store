<!-- src/views/ReturnRequestView.vue -->
<template>
    <div class="container py-4" style="max-width:720px">
        <div class="d-flex align-items-center gap-3 mb-4">
            <RouterLink to="/orders" class="btn btn-outline-secondary btn-sm">← Quay lại</RouterLink>
            <h4 class="fw-bold mb-0">🔄 Yêu cầu trả hàng</h4>
        </div>

        <div v-if="loading" class="text-center py-5">
            <div class="spinner-border text-primary"></div>
        </div>

        <div v-else-if="!order" class="text-center py-5">
            <div class="fs-1 mb-2">😕</div>
            <h5 class="text-muted">Không tìm thấy đơn hàng</h5>
            <RouterLink to="/orders" class="btn btn-primary mt-3">Quay lại đơn hàng</RouterLink>
        </div>

        <div v-else>
            <!-- Order info -->
            <div class="card border-0 shadow-sm p-3 mb-3">
                <div class="d-flex justify-content-between align-items-center flex-wrap gap-2">
                    <span class="fw-bold font-monospace text-primary">#{{ order.orderCode }}</span>
                    <span class="text-muted small">{{ formatDate(order.createdAt) }}</span>
                </div>
                <div v-if="returnDeadline" class="alert alert-warning py-2 small mb-0 mt-2">
                    ⏰ <strong>Thời hạn trả hàng:</strong> {{ returnDeadline }} (7 ngày sau khi nhận)
                </div>
            </div>

            <!-- Items -->
            <div class="card border-0 shadow-sm p-3 mb-3">
                <h6 class="fw-bold mb-3">Chọn sản phẩm muốn trả</h6>

                <div v-for="unit in expandedUnits" :key="unit.unitKey"
                    class="unit-row"
                    :class="{ 'unit-selected': selectedUnitKeys.includes(unit.unitKey) }"
                    @click="toggleUnit(unit.unitKey)">
                    <input type="checkbox" class="form-check-input flex-shrink-0"
                        :checked="selectedUnitKeys.includes(unit.unitKey)"
                        @click.stop="toggleUnit(unit.unitKey)">
                    <div class="flex-grow-1 min-w-0">
                        <div class="fw-semibold small">{{ unit.laptopName }}</div>
                        <div class="text-muted" style="font-size:0.8rem">{{ unit.variantInfo }}</div>
                        <div v-if="unit.quantity > 1" class="text-secondary" style="font-size:0.75rem">
                            Máy {{ unit.unitIndex + 1 }} / {{ unit.quantity }}
                        </div>
                    </div>
                    <span class="fw-bold text-danger small flex-shrink-0">{{ formatPrice(unit.unitPrice) }}</span>
                </div>

                <div class="mt-3">
                    <button class="btn btn-link btn-sm p-0 text-secondary text-decoration-none"
                        @click="toggleAll">
                        {{ selectedUnitKeys.length === expandedUnits.length ? 'Bỏ chọn tất cả' : 'Chọn tất cả' }}
                    </button>
                </div>
                <div v-if="errors.items" class="text-danger small mt-1">{{ errors.items }}</div>
            </div>

            <!-- Form -->
            <div class="card border-0 shadow-sm p-3 mb-3">
                <div class="mb-3">
                    <label class="form-label fw-semibold small">Lý do trả hàng <span class="text-danger">*</span></label>
                    <select v-model="form.reason" class="form-select" :class="{ 'is-invalid': errors.reason }">
                        <option value="">-- Chọn lý do --</option>
                        <option v-for="r in reasons" :key="r" :value="r">{{ r }}</option>
                    </select>
                    <div class="invalid-feedback">{{ errors.reason }}</div>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-semibold small">Mô tả chi tiết</label>
                    <textarea v-model="form.description" class="form-control" rows="2"
                        placeholder="Mô tả cụ thể vấn đề..."></textarea>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-semibold small">Ảnh máy lỗi (tùy chọn)</label>
                    <input type="file" class="form-control" accept="image/*" @change="onImageChange">
                    <img v-if="imagePreview" :src="imagePreview" class="mt-2 rounded border" style="max-height:100px">
                </div>

                <div class="bg-light border rounded p-3 mb-3" :class="{'border-danger': errors.bankName || errors.bankAccountNumber || errors.bankAccountName}">
                    <p class="fw-semibold small mb-2">🏦 Thông tin tài khoản nhận hoàn tiền <span class="text-danger">*</span></p>
                    <div class="row g-2">
                        <div class="col-md-4">
                            <input v-model="form.bankName" type="text"
                                class="form-control form-control-sm" :class="{ 'is-invalid': errors.bankName }"
                                placeholder="Tên ngân hàng (VD: Vietcombank)">
                            <div v-if="errors.bankName" class="invalid-feedback">{{ errors.bankName }}</div>
                        </div>
                        <div class="col-md-4">
                            <input v-model="form.bankAccountNumber" type="text"
                                class="form-control form-control-sm" :class="{ 'is-invalid': errors.bankAccountNumber }"
                                placeholder="Số tài khoản"
                                @input="form.bankAccountNumber = form.bankAccountNumber.replace(/\D/g, '')">
                            <div v-if="errors.bankAccountNumber" class="invalid-feedback">{{ errors.bankAccountNumber }}</div>
                        </div>
                        <div class="col-md-4">
                            <input v-model="form.bankAccountName" type="text"
                                class="form-control form-control-sm" :class="{ 'is-invalid': errors.bankAccountName }"
                                placeholder="Tên chủ tài khoản (IN HOA)"
                                style="text-transform:uppercase"
                                @input="form.bankAccountName = form.bankAccountName.toUpperCase()">
                            <div v-if="errors.bankAccountName" class="invalid-feedback">{{ errors.bankAccountName }}</div>
                        </div>
                    </div>
                </div>

                <div v-if="error" class="alert alert-danger py-2 small mb-3">{{ error }}</div>

                <div class="d-flex gap-2 align-items-center flex-wrap">
                    <button class="btn btn-danger px-4" @click="submit" :disabled="submitting">
                        <span v-if="submitting" class="spinner-border spinner-border-sm me-1"></span>
                        Gửi yêu cầu trả hàng
                    </button>
                    <RouterLink to="/orders" class="btn btn-outline-secondary">Hủy</RouterLink>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../api/axios'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const order = ref(null)
const reasons = ref([])
const selectedUnitKeys = ref([])
const imageFile = ref(null)
const imagePreview = ref(null)
const submitting = ref(false)
const error = ref('')
const errors = reactive({ items: '', reason: '', bankName: '', bankAccountNumber: '', bankAccountName: '' })

const form = reactive({
    reason: '',
    description: '',
    bankName: '',
    bankAccountNumber: '',
    bankAccountName: '',
})

const expandedUnits = computed(() => {
    if (!order.value?.items) return []
    const result = []
    for (const item of order.value.items) {
        for (let i = 0; i < item.quantity; i++) {
            result.push({
                unitKey: `${item.id}_${i}`,
                itemId: item.id,
                laptopName: item.laptopName,
                variantInfo: item.variantInfo,
                quantity: item.quantity,
                unitIndex: i,
                unitPrice: Number(item.subtotal) / item.quantity, // subtotal already includes warrantyFee
            })
        }
    }
    return result
})

const selectedRefundAmount = computed(() => {
    const itemIds = new Set(selectedUnitKeys.value.map(k => Number(k.split('_')[0])))
    if (!order.value?.items) return 0

    const selectedTotal = order.value.items
        .filter(item => itemIds.has(item.id))
        .reduce((sum, item) => sum + Number(item.subtotal), 0) // subtotal includes warranty

    const isFullReturn = selectedUnitKeys.value.length === expandedUnits.value.length
    if (isFullReturn) {
        // Full return: refund everything the customer paid
        return selectedTotal
            + Number(order.value.shippingFee || 0)
            - Number(order.value.discountAmount || 0)
    }

    // Partial return: proportionally deduct discount, no shipping refund
    const totalItemsSubtotal = order.value.items.reduce((s, i) => s + Number(i.subtotal), 0)
    const discountRatio = totalItemsSubtotal > 0 ? selectedTotal / totalItemsSubtotal : 0
    const proportionalDiscount = Number(order.value.discountAmount || 0) * discountRatio
    return Math.max(0, selectedTotal - proportionalDiscount)
})

const returnDeadline = computed(() => {
    if (!order.value?.updatedAt) return ''
    const d = parseDate(order.value.updatedAt) || new Date()
    d.setDate(d.getDate() + 7)
    return d.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
})

function parseDate(d) {
    if (!d) return null
    if (Array.isArray(d)) return new Date(d[0], d[1] - 1, d[2], d[3] || 0, d[4] || 0, d[5] || 0)
    const str = String(d).replace(/(\.\d{3})\d+/, '$1')
    const dt = new Date(str)
    return isNaN(dt.getTime()) ? null : dt
}

function toggleUnit(key) {
    const idx = selectedUnitKeys.value.indexOf(key)
    if (idx === -1) selectedUnitKeys.value.push(key)
    else selectedUnitKeys.value.splice(idx, 1)
}

function toggleAll() {
    if (selectedUnitKeys.value.length === expandedUnits.value.length) {
        selectedUnitKeys.value = []
    } else {
        selectedUnitKeys.value = expandedUnits.value.map(u => u.unitKey)
    }
}

function onImageChange(e) {
    const file = e.target.files[0]
    if (!file) return
    imageFile.value = file
    imagePreview.value = URL.createObjectURL(file)
}

async function submit() {
    errors.items = ''
    errors.reason = ''
    errors.bankName = ''
    errors.bankAccountNumber = ''
    errors.bankAccountName = ''
    error.value = ''

    if (selectedUnitKeys.value.length === 0) {
        errors.items = 'Vui lòng chọn ít nhất 1 sản phẩm muốn trả'
        return
    }
    if (!form.reason) {
        errors.reason = 'Vui lòng chọn lý do trả hàng'
        return
    }
    if (!form.bankName.trim()) {
        errors.bankName = 'Vui lòng nhập tên ngân hàng'
        return
    }
    if (!form.bankAccountNumber.trim()) {
        errors.bankAccountNumber = 'Vui lòng nhập số tài khoản'
        return
    }
    if (!form.bankAccountName.trim()) {
        errors.bankAccountName = 'Vui lòng nhập tên chủ tài khoản'
        return
    }

    const selectedItemIds = [...new Set(selectedUnitKeys.value.map(k => Number(k.split('_')[0])))]
    const isFullReturn = selectedUnitKeys.value.length === expandedUnits.value.length

    submitting.value = true
    try {
        const payload = {
            orderId: order.value.id,
            reason: form.reason,
            description: form.description || null,
            bankName: form.bankName || null,
            bankAccountNumber: form.bankAccountNumber || null,
            bankAccountName: form.bankAccountName || null,
            orderItemIds: isFullReturn ? null : selectedItemIds,
        }
        const res = await api.post('/returns', payload)
        const returnId = res.data.data.id

        if (imageFile.value) {
            const fd = new FormData()
            fd.append('file', imageFile.value)
            await api.post(`/returns/${returnId}/upload-image`, fd, {
                headers: { 'Content-Type': 'multipart/form-data' }
            })
        }

        router.push({ path: '/orders', query: { tab: 'RETURNED' } })
    } catch (e) {
        error.value = e.response?.data?.message || 'Không thể gửi yêu cầu trả hàng'
    } finally {
        submitting.value = false
    }
}

function formatPrice(p) {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p || 0)
}

function formatDate(d) {
    return new Date(d).toLocaleDateString('vi-VN')
}

onMounted(async () => {
    try {
        const [orderRes, reasonsRes] = await Promise.all([
            api.get(`/orders/${route.params.orderCode}`),
            api.get('/returns/reasons'),
        ])
        order.value = orderRes.data.data
        reasons.value = reasonsRes.data.data || []
    } catch (e) {
        console.error(e)
    } finally {
        loading.value = false
    }
})
</script>

<style scoped>
.unit-row {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 10px 8px;
    border-radius: 8px;
    border: 1px solid #e9ecef;
    margin-bottom: 8px;
    cursor: pointer;
    transition: background 0.15s, border-color 0.15s;
}
.unit-row:hover { background: #f8f9fa; }
.unit-row.unit-selected {
    background: rgba(13, 110, 253, 0.05);
    border-color: #0d6efd;
}
</style>
