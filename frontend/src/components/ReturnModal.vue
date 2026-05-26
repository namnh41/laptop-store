<!-- src/components/ReturnModal.vue -->
<template>
    <div class="modal fade show d-block" tabindex="-1" style="background:rgba(0,0,0,0.5)" @click.self="$emit('close')">
        <div class="modal-dialog modal-dialog-centered modal-lg">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title">📦 Yêu cầu trả hàng</h5>
                    <button type="button" class="btn-close" @click="$emit('close')"></button>
                </div>
                <div class="modal-body">
                    <div class="alert alert-warning py-2 small mb-3">
                        ⏰ Thời hạn trả hàng: <strong>7 ngày</strong> kể từ ngày nhận hàng.
                        Đội ngũ sẽ liên hệ xác nhận trong 1-2 ngày làm việc.
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-semibold">Lý do trả hàng <span class="text-danger">*</span></label>
                        <select v-model="form.reason" class="form-select">
                            <option value="">-- Chọn lý do --</option>
                            <option v-for="r in reasons" :key="r" :value="r">{{ r }}</option>
                        </select>
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-semibold">Mô tả chi tiết lỗi</label>
                        <textarea v-model="form.description" class="form-control" rows="3"
                            placeholder="Mô tả cụ thể vấn đề bạn gặp phải..."></textarea>
                    </div>

                    <div class="mb-3">
                        <label class="form-label fw-semibold">Ảnh máy (tùy chọn)</label>
                        <input type="file" class="form-control" accept="image/*" @change="onFileChange">
                        <div v-if="previewUrl" class="mt-2">
                            <img :src="previewUrl" class="img-thumbnail" style="max-height:150px">
                        </div>
                    </div>

                    <hr>
                    <p class="fw-semibold mb-2">Thông tin ngân hàng nhận hoàn tiền</p>

                    <div class="row g-3">
                        <div class="col-md-4">
                            <label class="form-label">Tên ngân hàng</label>
                            <input v-model="form.bankName" type="text" class="form-control"
                                placeholder="VD: Vietcombank, BIDV...">
                        </div>
                        <div class="col-md-4">
                            <label class="form-label">Số tài khoản</label>
                            <input v-model="form.bankAccountNumber" type="text" class="form-control"
                                placeholder="Số tài khoản">
                        </div>
                        <div class="col-md-4">
                            <label class="form-label">Tên chủ tài khoản</label>
                            <input v-model="form.bankAccountName" type="text" class="form-control"
                                placeholder="Tên in hoa như trên thẻ">
                        </div>
                    </div>

                    <div v-if="error" class="alert alert-danger py-2 small mt-3">{{ error }}</div>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-secondary" @click="$emit('close')">Đóng</button>
                    <button class="btn btn-danger" @click="submit" :disabled="submitting || !form.reason">
                        <span v-if="submitting" class="spinner-border spinner-border-sm me-1"></span>
                        Gửi yêu cầu trả hàng
                    </button>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api/axios'

const props = defineProps({
    orderId: { type: Number, required: true }
})
const emit = defineEmits(['close', 'done'])

const reasons = ref([])
const previewUrl = ref(null)
const imageFile = ref(null)
const submitting = ref(false)
const error = ref('')

const form = ref({
    reason: '',
    description: '',
    bankName: '',
    bankAccountNumber: '',
    bankAccountName: ''
})

onMounted(async () => {
    try {
        const res = await api.get('/returns/reasons')
        reasons.value = res.data.data || []
    } catch { }
})

function onFileChange(e) {
    const file = e.target.files[0]
    if (!file) return
    imageFile.value = file
    previewUrl.value = URL.createObjectURL(file)
}

async function submit() {
    if (!form.value.reason) { error.value = 'Vui lòng chọn lý do trả hàng'; return }
    submitting.value = true
    error.value = ''
    try {
        const res = await api.post('/returns', { orderId: props.orderId, ...form.value })
        const returnId = res.data.data.id

        if (imageFile.value) {
            const fd = new FormData()
            fd.append('file', imageFile.value)
            await api.post(`/returns/${returnId}/upload-image`, fd, {
                headers: { 'Content-Type': 'multipart/form-data' }
            })
        }
        emit('done')
    } catch (e) {
        error.value = e.response?.data?.message || 'Không thể gửi yêu cầu trả hàng'
    } finally {
        submitting.value = false
    }
}
</script>
