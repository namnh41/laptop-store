<!-- src/components/ReviewModal.vue -->
<template>
    <div class="modal fade show d-block" tabindex="-1" style="background:rgba(0,0,0,0.5)" @click.self="$emit('close')">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title">⭐ Đánh giá sản phẩm</h5>
                    <button type="button" class="btn-close" @click="$emit('close')"></button>
                </div>
                <div class="modal-body">
                    <p class="fw-bold mb-1">{{ item.laptopName }}</p>
                    <p class="text-muted small mb-3">{{ item.variantInfo }}</p>

                    <!-- Star rating -->
                    <div class="mb-3">
                        <label class="form-label">Số sao <span class="text-danger">*</span></label>
                        <div class="d-flex gap-1">
                            <button v-for="s in 5" :key="s" type="button"
                                class="btn btn-sm"
                                :class="s <= rating ? 'btn-warning' : 'btn-outline-secondary'"
                                style="font-size:1.4rem; padding:2px 6px"
                                @click="rating = s">★</button>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label">Tiêu đề</label>
                        <input v-model="title" type="text" class="form-control" placeholder="Tóm tắt đánh giá" maxlength="200">
                    </div>

                    <div class="mb-3">
                        <label class="form-label">Nội dung đánh giá</label>
                        <textarea v-model="content" class="form-control" rows="4"
                            placeholder="Chia sẻ trải nghiệm của bạn về sản phẩm này..."></textarea>
                    </div>

                    <div v-if="error" class="alert alert-danger py-2 small">{{ error }}</div>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-secondary" @click="$emit('close')">Đóng</button>
                    <button class="btn btn-primary" @click="submit" :disabled="submitting || rating === 0">
                        <span v-if="submitting" class="spinner-border spinner-border-sm me-1"></span>
                        Gửi đánh giá
                    </button>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../api/axios'

const props = defineProps({
    item: { type: Object, required: true }
})
const emit = defineEmits(['close', 'done'])

const rating = ref(0)
const title = ref('')
const content = ref('')
const submitting = ref(false)
const error = ref('')

async function submit() {
    if (rating.value === 0) { error.value = 'Vui lòng chọn số sao'; return }
    submitting.value = true
    error.value = ''
    try {
        await api.post('/reviews', {
            orderItemId: props.item.orderItemId,
            rating: rating.value,
            title: title.value,
            content: content.value
        })
        emit('done')
    } catch (e) {
        error.value = e.response?.data?.message || 'Không thể gửi đánh giá'
    } finally {
        submitting.value = false
    }
}
</script>
