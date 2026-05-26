<!-- src/views/ForgotPasswordView.vue -->
<template>
    <div class="min-vh-100 d-flex align-items-center bg-light">
        <div class="container">
            <div class="row justify-content-center">
                <div class="col-md-5">
                    <div class="card border-0 shadow-sm p-4">
                        <div class="text-center mb-4">
                            <RouterLink to="/" class="text-decoration-none">
                                <h4 class="fw-bold text-primary">🖥️ LaptopStore</h4>
                            </RouterLink>
                            <h5 class="fw-bold mt-2">Quên mật khẩu</h5>
                            <p class="text-muted small">Nhập email để nhận hướng dẫn đặt lại mật khẩu</p>
                        </div>

                        <div v-if="sent" class="alert alert-success text-center">
                            ✅ Nếu email tồn tại, bạn sẽ nhận được hướng dẫn qua email trong vài phút.
                            <div class="mt-2">
                                <RouterLink to="/login" class="btn btn-primary btn-sm">Về đăng nhập</RouterLink>
                            </div>
                        </div>

                        <template v-else>
                            <div class="mb-3">
                                <label class="form-label fw-bold">Email</label>
                                <input v-model="email" type="email" class="form-control"
                                    placeholder="example@gmail.com" @keyup.enter="submit">
                            </div>
                            <div v-if="error" class="alert alert-danger py-2 small">{{ error }}</div>
                            <button class="btn btn-primary w-100" @click="submit" :disabled="loading">
                                <span v-if="loading" class="spinner-border spinner-border-sm me-1"></span>
                                Gửi hướng dẫn
                            </button>
                            <div class="text-center mt-3">
                                <RouterLink to="/login" class="small text-muted">← Quay lại đăng nhập</RouterLink>
                            </div>
                        </template>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '../api/axios'

const email = ref('')
const loading = ref(false)
const error = ref('')
const sent = ref(false)

async function submit() {
    if (!email.value.trim()) { error.value = 'Vui lòng nhập email'; return }
    loading.value = true
    error.value = ''
    try {
        await api.post('/auth/forgot-password', { email: email.value })
        sent.value = true
    } catch (e) {
        error.value = e.response?.data?.message || 'Có lỗi xảy ra, vui lòng thử lại'
    } finally {
        loading.value = false
    }
}
</script>
