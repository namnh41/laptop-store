<template>
    <div class="min-vh-100 py-5" style="background: var(--bg-gradient);">
        <div class="container">
            <div class="row">
                <!-- Sidebar -->
                <div class="col-lg-3 mb-4">
                    <div class="card glass-card border-0 p-4 text-center h-100">
                        <div class="position-relative d-inline-block mx-auto mb-3">
                            <img :src="user?.avatarUrl || 'https://api.dicebear.com/7.x/avataaars/svg?seed=' + user?.email" 
                                class="rounded-circle shadow-sm" width="120" height="120" style="object-fit: cover; border: 4px solid white;">
                            <button class="btn btn-primary btn-sm position-absolute bottom-0 end-0 rounded-circle shadow" style="width: 32px; height: 32px; padding: 0;">
                                <i class="bi bi-camera-fill"></i>
                            </button>
                        </div>
                        <h5 class="fw-bold mb-1">{{ user?.fullName || 'Người dùng' }}</h5>
                        <p class="text-muted small mb-3">{{ user?.email }}</p>
                        <span class="badge bg-primary px-3 py-2 rounded-pill">{{ user?.role === 'ADMIN' ? 'Quản trị viên' : 'Khách hàng' }}</span>

                        <hr class="my-4" style="opacity: 0.1;">
                        
                        <div class="nav flex-column nav-pills text-start" role="tablist">
                            <button class="nav-link text-start fw-medium mb-2" :class="{ active: activeTab === 'profile' }" @click="activeTab = 'profile'">
                                <i class="bi bi-person-badge me-2"></i> Thông tin cá nhân
                            </button>
                            <button class="nav-link text-start fw-medium mb-2" :class="{ active: activeTab === 'password' }" @click="activeTab = 'password'" v-if="user?.provider !== 'GOOGLE'">
                                <i class="bi bi-shield-lock me-2"></i> Đổi mật khẩu
                            </button>
                            <button class="nav-link text-start fw-medium text-danger mt-4" @click="handleLogout">
                                <i class="bi bi-box-arrow-right me-2"></i> Đăng xuất
                            </button>
                        </div>
                    </div>
                </div>

                <!-- Main Content -->
                <div class="col-lg-9">
                    <div class="card glass-card border-0 p-4 p-md-5 h-100">
                        
                        <!-- Tab: Profile -->
                        <div v-if="activeTab === 'profile'" class="fade-enter-active">
                            <h4 class="fw-bold mb-4">Thông tin cá nhân</h4>
                            <div class="row g-4">
                                <div class="col-md-6">
                                    <label class="form-label fw-bold small text-muted text-uppercase">Họ và tên</label>
                                    <input type="text" class="form-control form-control-lg" v-model="profileForm.fullName">
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label fw-bold small text-muted text-uppercase">Số điện thoại</label>
                                    <input type="text" class="form-control form-control-lg" v-model="profileForm.phone" placeholder="Chưa cập nhật">
                                </div>
                                <div class="col-md-12">
                                    <label class="form-label fw-bold small text-muted text-uppercase">Email</label>
                                    <input type="email" class="form-control form-control-lg bg-light" :value="user?.email" disabled>
                                    <small class="text-muted mt-1 d-block"><i class="bi bi-info-circle me-1"></i> Email không thể thay đổi</small>
                                </div>
                            </div>
                            <div class="mt-4 pt-3 border-top">
                                <button class="btn btn-primary btn-lg px-5" @click="updateProfile" :disabled="loading.profile">
                                    <span v-if="loading.profile" class="spinner-border spinner-border-sm me-2"></span>
                                    Cập nhật thông tin
                                </button>
                            </div>
                        </div>

                        <!-- Tab: Password -->
                        <div v-if="activeTab === 'password'" class="fade-enter-active">
                            <h4 class="fw-bold mb-4">Đổi mật khẩu</h4>
                            <div class="row g-4 max-w-md">
                                <div class="col-md-8">
                                    <label class="form-label fw-bold small text-muted text-uppercase">Mật khẩu hiện tại</label>
                                    <input type="password" class="form-control form-control-lg" v-model="passwordForm.oldPassword">
                                </div>
                                <div class="col-md-8">
                                    <label class="form-label fw-bold small text-muted text-uppercase">Mật khẩu mới</label>
                                    <input type="password" class="form-control form-control-lg" v-model="passwordForm.newPassword">
                                </div>
                                <div class="col-md-8">
                                    <label class="form-label fw-bold small text-muted text-uppercase">Xác nhận mật khẩu mới</label>
                                    <input type="password" class="form-control form-control-lg" v-model="passwordForm.confirmPassword">
                                </div>
                            </div>
                            
                            <!-- Messages -->
                            <div v-if="passwordMsg" class="alert mt-4 py-2 small border-0 shadow-sm rounded-3 col-md-8" :class="passwordMsgType">
                                {{ passwordMsg }}
                            </div>

                            <div class="mt-4 pt-3 border-top">
                                <button class="btn btn-primary btn-lg px-5" @click="changePassword" :disabled="loading.password">
                                    <span v-if="loading.password" class="spinner-border spinner-border-sm me-2"></span>
                                    Lưu mật khẩu mới
                                </button>
                            </div>
                        </div>

                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/authStore'
import api from '../api/axios'

const router = useRouter()
const authStore = useAuthStore()

const user = ref(authStore.user)
const activeTab = ref('profile')

const profileForm = ref({
    fullName: user.value?.fullName || '',
    phone: user.value?.phone || ''
})

const passwordForm = ref({
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
})

const loading = ref({ profile: false, password: false })
const passwordMsg = ref('')
const passwordMsgType = ref('alert-info')

onMounted(async () => {
    // Refresh user data if needed
    try {
        const res = await api.get('/users/me')
        user.value = res.data.data
        authStore.user = user.value
        profileForm.value.fullName = user.value.fullName
        profileForm.value.phone = user.value.phone
    } catch (e) {
        console.error('Failed to load user', e)
    }
})

async function updateProfile() {
    loading.value.profile = true
    try {
        const res = await api.put('/users/me', profileForm.value)
        user.value = res.data.data
        authStore.user = user.value
        alert('Cập nhật thông tin thành công!')
    } catch (e) {
        alert(e.response?.data?.message || 'Có lỗi xảy ra')
    } finally {
        loading.value.profile = false
    }
}

async function changePassword() {
    if (!passwordForm.value.oldPassword || !passwordForm.value.newPassword) {
        showMsg('Vui lòng nhập đủ thông tin', 'alert-danger')
        return
    }
    if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
        showMsg('Xác nhận mật khẩu không khớp', 'alert-danger')
        return
    }

    loading.value.password = true
    try {
        // Giả sử API có endpoint này. Nếu chưa có backend sẽ báo lỗi.
        await api.put('/users/me/password', {
            oldPassword: passwordForm.value.oldPassword,
            newPassword: passwordForm.value.newPassword
        })
        showMsg('Đổi mật khẩu thành công!', 'alert-success')
        passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
    } catch (e) {
        showMsg(e.response?.data?.message || 'Tính năng chưa hỗ trợ ở backend hoặc lỗi', 'alert-danger')
    } finally {
        loading.value.password = false
    }
}

function showMsg(msg, type) {
    passwordMsg.value = msg
    passwordMsgType.value = type
    setTimeout(() => { passwordMsg.value = '' }, 3000)
}

function handleLogout() {
    if(confirm('Bạn có chắc chắn muốn đăng xuất?')) {
        authStore.logout()
        router.push('/')
    }
}
</script>

<style scoped>
.nav-pills .nav-link {
    color: #475569;
    border-radius: 0.75rem;
    padding: 0.75rem 1.25rem;
    transition: all 0.2s ease;
}
.nav-pills .nav-link:hover {
    background-color: rgba(79, 70, 229, 0.05);
    color: var(--primary-color);
}
.nav-pills .nav-link.active {
    background-color: var(--primary-color);
    color: white;
    box-shadow: 0 4px 12px rgba(79, 70, 229, 0.3);
}
.nav-pills .nav-link.text-danger:hover {
    background-color: rgba(220, 53, 69, 0.1);
    color: #dc3545 !important;
}
</style>