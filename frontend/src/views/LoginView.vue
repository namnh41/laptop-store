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
                                <RouterLink to="/forgot-password" class="small text-primary text-decoration-none">
                                    Quên mật khẩu?
                                </RouterLink>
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

                        <!-- Google Login -->
                        <div id="google-signin-btn" class="d-flex justify-content-center mb-3"></div>
                        <div v-if="googleError" class="alert alert-danger py-2 small mb-2">{{ googleError }}</div>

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
import { ref, onMounted } from 'vue'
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
const googleError = ref('')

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
        const redirect = route.query.redirect || '/'
        router.push(redirect)
    } catch (e) {
        loginError.value = e.response?.data?.message || 'Email hoặc mật khẩu không đúng'
    } finally {
        loading.value = false
    }
}

function decodeJwtPayload(token) {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')
    const bytes = Uint8Array.from(atob(base64), c => c.charCodeAt(0))
    return JSON.parse(new TextDecoder().decode(bytes))
}

async function handleGoogleCredential(response) {
    googleError.value = ''
    try {
        const payload = decodeJwtPayload(response.credential)
        await authStore.loginWithGoogle(
            payload.sub,
            payload.email,
            payload.name,
            payload.picture
        )
        const redirect = route.query.redirect || '/'
        router.push(redirect)
    } catch (e) {
        googleError.value = e.response?.data?.message || 'Đăng nhập Google thất bại'
    }
}

onMounted(() => {
    const clientId = import.meta.env.VITE_GOOGLE_CLIENT_ID
    if (!clientId || clientId === 'YOUR_GOOGLE_CLIENT_ID_HERE') return

    const script = document.createElement('script')
    script.src = 'https://accounts.google.com/gsi/client'
    script.async = true
    script.defer = true
    script.onload = () => {
        window.google.accounts.id.initialize({
            client_id: clientId,
            callback: handleGoogleCredential,
        })
        window.google.accounts.id.renderButton(
            document.getElementById('google-signin-btn'),
            { theme: 'outline', size: 'large', width: 340, text: 'signin_with', locale: 'vi' }
        )
    }
    document.head.appendChild(script)
})
</script>