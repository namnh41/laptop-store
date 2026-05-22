<!-- src/views/LoginView.vue -->
<template>
    <div class="min-vh-100 d-flex align-items-center bg-light">
        <div class="container">
            <div class="row justify-content-center">
                <div class="col-md-5">
                    <div class="card border-0 shadow-sm p-4">

                        <!-- Header -->
                        <div class="text-center mb-4">
                            <RouterLink to="/" class="text-decoration-none">
                                <h4 class="fw-bold text-primary">🖥️ LaptopStore</h4>
                            </RouterLink>
                            <h5 class="fw-bold mt-2">Đăng nhập</h5>
                            <p class="text-muted small">Chào mừng bạn quay trở lại!</p>
                        </div>

                        <!-- Form -->
                        <div class="mb-3">
                            <label class="form-label fw-bold">Email</label>
                            <input v-model="form.email" type="email" class="form-control"
                                :class="{ 'is-invalid': errors.email }" placeholder="example@gmail.com"
                                @keyup.enter="handleLogin">
                            <div class="invalid-feedback">{{ errors.email }}</div>
                        </div>

                        <div class="mb-3">
                            <div class="d-flex justify-content-between">
                                <label class="form-label fw-bold">Mật khẩu</label>
                                <a href="#" class="small text-primary text-decoration-none">
                                    Quên mật khẩu?
                                </a>
                            </div>
                            <div class="input-group">
                                <input v-model="form.password" :type="showPassword ? 'text' : 'password'"
                                    class="form-control" :class="{ 'is-invalid': errors.password }"
                                    placeholder="Nhập mật khẩu" @keyup.enter="handleLogin">
                                <button class="btn btn-outline-secondary" type="button"
                                    @click="showPassword = !showPassword">
                                    {{ showPassword ? '🙈' : '👁️' }}
                                </button>
                                <div class="invalid-feedback">{{ errors.password }}</div>
                            </div>
                        </div>

                        <!-- Lỗi đăng nhập -->
                        <div v-if="loginError" class="alert alert-danger py-2 small">
                            {{ loginError }}
                        </div>

                        <!-- Nút đăng nhập -->
                        <button class="btn btn-primary w-100 btn-lg mb-3" @click="handleLogin" :disabled="loading">
                            <span v-if="loading" class="spinner-border spinner-border-sm me-2"></span>
                            {{ loading ? 'Đang đăng nhập...' : 'Đăng nhập' }}
                        </button>

                        <!-- Divider -->
                        <div class="d-flex align-items-center mb-3">
                            <hr class="flex-grow-1">
                            <span class="mx-2 text-muted small">hoặc</span>
                            <hr class="flex-grow-1">
                        </div>

                        <!-- Google Login (UI only, tích hợp sau) -->
                        <button class="btn btn-outline-secondary w-100 mb-3" @click="handleGoogleLogin">
                            <img src="https://www.google.com/favicon.ico" width="18" class="me-2">
                            Đăng nhập với Google
                        </button>

                        <!-- Link đăng ký -->
                        <p class="text-center text-muted small mb-0">
                            Chưa có tài khoản?
                            <RouterLink to="/register" class="text-primary fw-bold text-decoration-none">
                                Đăng ký ngay
                            </RouterLink>
                        </p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '../stores/authStore'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const form = ref({ email: '', password: '' })
const errors = ref({})
const loginError = ref('')
const loading = ref(false)
const showPassword = ref(false)

function validate() {
    errors.value = {}
    if (!form.value.email.trim()) errors.value.email = 'Vui lòng nhập email'
    if (!form.value.password.trim()) errors.value.password = 'Vui lòng nhập mật khẩu'
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    if (form.value.email && !emailRegex.test(form.value.email)) {
        errors.value.email = 'Email không hợp lệ'
    }
    return Object.keys(errors.value).length === 0
}

async function handleLogin() {
    if (!validate()) return
    loading.value = true
    loginError.value = ''
    try {
        await authStore.login(form.value.email, form.value.password)
        // Redirect về trang trước đó nếu có
        const redirect = route.query.redirect || '/'
        router.push(redirect)
    } catch (e) {
        loginError.value = e.response?.data?.message || 'Email hoặc mật khẩu không đúng'
    } finally {
        loading.value = false
    }
}

function handleGoogleLogin() {
    // Tích hợp Google OAuth sau
    alert('Tính năng đang được phát triển!')
}
</script>