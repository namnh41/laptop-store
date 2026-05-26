<!-- src/views/ForceChangePasswordView.vue -->
<template>
    <div class="min-vh-100 d-flex align-items-center bg-light">
        <div class="container">
            <div class="row justify-content-center">
                <div class="col-md-5">
                    <div class="card border-0 shadow-sm p-4">
                        <div class="text-center mb-4">
                            <h4 class="fw-bold text-primary">🖥️ LaptopStore</h4>
                            <h5 class="fw-bold mt-2">Đổi mật khẩu</h5>
                            <p class="text-muted small">Bạn phải đổi mật khẩu trước khi tiếp tục sử dụng hệ thống.</p>
                        </div>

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
                            Xác nhận đổi mật khẩu
                        </button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api/axios'
import { useAuthStore } from '../stores/authStore'

const router = useRouter()
const authStore = useAuthStore()
const newPassword = ref('')
const confirmPassword = ref('')
const show = ref(false)
const loading = ref(false)
const error = ref('')

async function submit() {
    if (newPassword.value.length < 6) { error.value = 'Mật khẩu phải có ít nhất 6 ký tự'; return }
    if (newPassword.value !== confirmPassword.value) { error.value = 'Mật khẩu xác nhận không khớp'; return }
    loading.value = true
    error.value = ''
    try {
        await api.put('/users/me/force-change-password', {
            newPassword: newPassword.value,
            confirmPassword: confirmPassword.value
        })
        // Update local user state
        if (authStore.user) {
            authStore.user.mustChangePassword = false
            localStorage.setItem('user', JSON.stringify(authStore.user))
        }
        router.push('/')
    } catch (e) {
        error.value = e.response?.data?.message || 'Có lỗi xảy ra'
    } finally {
        loading.value = false
    }
}
</script>
