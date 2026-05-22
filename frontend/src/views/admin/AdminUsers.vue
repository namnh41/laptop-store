<template>
    <div>
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h4 class="fw-bold mb-0">Quản lý Khách hàng</h4>
            <button class="btn btn-primary rounded-pill px-4 shadow-sm" @click="fetchUsers">
                <i class="bi bi-arrow-clockwise me-1"></i> Làm mới
            </button>
        </div>

        <div class="card glass-card border-0 p-3">
            <div class="card-body p-0">
                <div v-if="loading" class="text-center py-5">
                    <div class="spinner-border text-primary" style="width: 3rem; height: 3rem;"></div>
                    <p class="text-muted mt-3 fw-medium">Đang tải dữ liệu...</p>
                </div>
                <div v-else class="table-responsive" style="border-radius: 0.75rem;">
                    <table class="table table-hover align-middle mb-0">
                        <thead style="background: rgba(248, 250, 252, 0.8);">
                            <tr>
                                <th class="py-3 px-4 border-0">ID</th>
                                <th class="py-3 border-0">Họ tên</th>
                                <th class="py-3 border-0">Email</th>
                                <th class="py-3 border-0">SĐT</th>
                                <th class="py-3 border-0">Vai trò</th>
                                <th class="py-3 border-0 text-center">Đăng ký qua</th>
                                <th class="py-3 px-4 border-0 text-end">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="user in users" :key="user.id" style="transition: all 0.2s;">
                                <td class="px-4 text-muted small fw-medium">#{{ user.id }}</td>
                                <td>
                                    <div class="d-flex align-items-center">
                                        <div class="rounded-circle bg-light d-flex align-items-center justify-content-center me-3" style="width: 40px; height: 40px; border: 2px solid white; box-shadow: 0 2px 5px rgba(0,0,0,0.05);">
                                            <span class="fw-bold text-primary">{{ user.fullName.charAt(0).toUpperCase() }}</span>
                                        </div>
                                        <span class="fw-bold text-dark">{{ user.fullName }}</span>
                                    </div>
                                </td>
                                <td class="text-muted">{{ user.email }}</td>
                                <td class="text-muted">{{ user.phone || '—' }}</td>
                                <td><span class="badge rounded-pill fw-medium px-3" :class="roleBadge(user.role)">{{ user.role }}</span></td>
                                <td class="text-center">
                                    <span class="badge bg-white text-dark border shadow-sm rounded-pill px-3" v-if="user.provider === 'GOOGLE'">
                                        <img src="https://www.google.com/favicon.ico" width="12" class="me-1"> Google
                                    </span>
                                    <span class="badge bg-white text-dark border shadow-sm rounded-pill px-3" v-else>
                                        <i class="bi bi-envelope-fill text-muted me-1"></i> Email
                                    </span>
                                </td>
                                <td class="px-4 text-end">
                                    <button class="btn btn-light btn-sm rounded-circle shadow-sm text-danger" 
                                        @click="deleteUser(user)"
                                        :disabled="user.role === 'ADMIN'"
                                        title="Xóa người dùng"
                                        style="width: 36px; height: 36px;">
                                        <i class="bi bi-trash-fill"></i>
                                    </button>
                                </td>
                            </tr>
                            <tr v-if="users.length === 0">
                                <td colspan="7" class="text-center text-muted py-5">
                                    <i class="bi bi-inbox fs-1 d-block mb-2 text-light"></i>
                                    Không có người dùng nào
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api/axios'

const users = ref([])
const loading = ref(false)

onMounted(() => fetchUsers())

async function fetchUsers() {
    loading.value = true
    try {
        const res = await api.get('/users')
        users.value = res.data.data || []
    } catch (e) { console.error(e) }
    finally { loading.value = false }
}

async function deleteUser(user) {
    if (!confirm('Xóa tài khoản ' + user.email + '?')) return
    try {
        await api.delete('/users/' + user.id)
        await fetchUsers()
    } catch (e) { alert(e.response?.data?.message || 'Lỗi xóa') }
}

function roleBadge(r) {
    return { ADMIN: 'bg-danger', STAFF: 'bg-warning text-dark', CUSTOMER: 'bg-primary', GUEST: 'bg-secondary' }[r] || 'bg-secondary'
}
</script>