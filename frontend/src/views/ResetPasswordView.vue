<!-- src/views/ResetPasswordView.vue -->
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
                            <h5 class="fw-bold mt-2">Đặt lại mật khẩu</h5>
                        </div>

                        <div v-if="!token" class="alert alert-danger text-center">
                            Link không hợp lệ. <RouterLink to="/forgot-password">Yêu cầu lại</RouterLink>
                        </div>

                        <div v-else-if="done" class="alert alert-success text-center">
                            ✅ Đặt lại mật khẩu thành công!
                            <div class="mt-2">
                                <RouterLink to="/login" class="btn btn-primary btn-sm">Đăng nhập ngay</RouterLink>
                            </div>
                        </div>

                        <template v-else>
                            <div class="mb-3">
                                <label class="form-label fw-bold">Mật khẩu mới</label>
                                <div class="input-group">
                                    <input v-model="newPassword" :type="show ? 'text' : 'password'"
                                        class="form-control" placeholder="Ít nhất 6 ký tự">
                                    <button class="btn btn-outline-secondary" @click="show = !show">
                                        {{ show ? '🙈' : '👁️' }}
                                    </button>
                                </div>
                            </div>
                            <div class="mb-3">
                                <label class="form-label fw-bold">Xác nhận mật khẩu</label>
                                <input v-model="confirmPassword" type="password" class="form-control"
                                    placeholder="Nhập lại mật khẩu mới" @keyup.enter="submit">
                            </div>
                            <div v-if="error" class="alert alert-danger py-2 small">{{ error }}</div>
                            <button class="btn btn-primary w-100" @click="submit" :disabled="loading">
                                <span v-if="loading" class="spinner-border spinner-border-sm me-1"></span>
                                Đặt lại mật khẩu
                            </button>
                        </template>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute } from 'vue-router'
import api from '../api/axios'

const route = useRoute()
const token = route.query.token || ''
const newPassword = ref('')
const confirmPassword = ref('')
const show = ref(false)
const loading = ref(false)
const error = ref('')
const done = ref(false)

async function submit() {
    if (newPassword.value.length < 6) { error.value = 'Mật khẩu phải có ít nhất 6 ký tự'; return }
    if (newPassword.value !== confirmPassword.value) { error.value = 'Mật khẩu xác nhận không khớp'; return }
    loading.value = true
    error.value = ''
    try {
        await api.post('/auth/reset-password', { token, newPassword: newPassword.value })
        done.value = true
    } catch (e) {
        error.value = e.response?.data?.message || 'Link không hợp lệ hoặc đã hết hạn'
    } finally {
        loading.value = false
    }
}
</script>
