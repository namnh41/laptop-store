<!-- src/views/LoginView.vue -->
<template>
    <div class="min-vh-100 d-flex align-items-center" style="background: var(--bg-gradient); position: relative; overflow: hidden;">
        <!-- Decorative background shapes -->
        <div style="position: absolute; top: -10%; left: -5%; width: 400px; height: 400px; background: rgba(79, 70, 229, 0.2); border-radius: 50%; filter: blur(60px);"></div>
        <div style="position: absolute; bottom: -10%; right: -5%; width: 400px; height: 400px; background: rgba(14, 165, 233, 0.2); border-radius: 50%; filter: blur(60px);"></div>

        <div class="container position-relative z-index-1">
            <div class="row justify-content-center">
                <div class="col-md-5 col-lg-4">
                    <div class="card glass-card p-4 p-md-5">

                        <!-- Header -->
                        <div class="text-center mb-4">
                            <RouterLink to="/" class="text-decoration-none">
                                <h3 class="fw-bold text-primary mb-0" style="letter-spacing: -0.5px;">LaptopStore</h3>
                            </RouterLink>
                            <h5 class="fw-bold mt-3 mb-1">Đăng nhập</h5>
                            <p class="text-muted small">Chào mừng bạn quay trở lại hệ thống!</p>
                        </div>

                        <!-- Form -->
                        <div class="mb-3">
                            <label class="form-label fw-bold small text-muted text-uppercase" style="letter-spacing: 0.5px;">Email</label>
                            <input v-model="form.email" type="email" class="form-control form-control-lg"
                                :class="{ 'is-invalid': errors.email }" placeholder="example@gmail.com"
                                @keyup.enter="handleLogin">
                            <div class="invalid-feedback">{{ errors.email }}</div>
                        </div>

                        <div class="mb-4">
                            <div class="d-flex justify-content-between align-items-center mb-1">
                                <label class="form-label fw-bold small text-muted text-uppercase mb-0" style="letter-spacing: 0.5px;">Mật khẩu</label>
                                <a href="#" class="small text-primary text-decoration-none fw-medium">
                                    Quên mật khẩu?
                                </a>
                            </div>
                            <div class="input-group input-group-lg">
                                <input v-model="form.password" :type="showPassword ? 'text' : 'password'"
                                    class="form-control" :class="{ 'is-invalid': errors.password }"
                                    placeholder="••••••••" @keyup.enter="handleLogin">
                                <button class="btn btn-outline-secondary bg-white border-start-0" type="button"
                                    @click="showPassword = !showPassword" style="border-color: #e2e8f0;">
                                    {{ showPassword ? '🙈' : '👁️' }}
                                </button>
                                <div class="invalid-feedback">{{ errors.password }}</div>
                            </div>
                        </div>

                        <!-- Lỗi đăng nhập -->
                        <div v-if="loginError" class="alert alert-danger py-2 small border-0 shadow-sm rounded-3">
                            <i class="bi bi-exclamation-circle-fill me-1"></i> {{ loginError }}
                        </div>

                        <!-- Nút đăng nhập -->
                        <button class="btn btn-primary w-100 btn-lg mb-4" @click="handleLogin" :disabled="loading" style="border-radius: 0.75rem;">
                            <span v-if="loading" class="spinner-border spinner-border-sm me-2"></span>
                            {{ loading ? 'Đang xác thực...' : 'Đăng nhập ngay' }}
                        </button>

                        <!-- Divider -->
                        <div class="d-flex align-items-center mb-4">
                            <hr class="flex-grow-1" style="opacity: 0.15;">
                            <span class="mx-3 text-muted small fw-medium text-uppercase" style="letter-spacing: 1px;">Hoặc</span>
                            <hr class="flex-grow-1" style="opacity: 0.15;">
                        </div>

                        <!-- Google Login -->
                        <button class="btn btn-light w-100 mb-4 shadow-sm border-0 d-flex justify-content-center align-items-center gap-2" @click="handleGoogleLogin" style="border-radius: 0.75rem; padding: 0.6rem;">
                            <img src="https://www.google.com/favicon.ico" width="20">
                            <span class="fw-medium text-dark">Tiếp tục với Google</span>
                        </button>

                        <!-- Link đăng ký -->
                        <p class="text-center text-muted small mb-0">
                            Chưa có tài khoản?
                            <RouterLink to="/register" class="text-primary fw-bold text-decoration-none ms-1">
                                Tạo tài khoản mới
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