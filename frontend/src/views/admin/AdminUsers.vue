<template>
    <div>
        <div v-if="!authStore.isAdmin" class="alert alert-warning">
            Bạn không có quyền truy cập trang này. Chỉ ADMIN mới có thể quản lý tài khoản.
        </div>
        <div v-else class="card border-0 shadow-sm">
            <div class="card-body p-0">
                <div v-if="loading" class="text-center py-4">
                    <div class="spinner-border text-primary"></div>
                </div>
                <div v-else class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>ID</th>
                                <th>Họ tên</th>
                                <th>Email</th>
                                <th>SĐT</th>
                                <th>Vai trò</th>
                                <th>Đăng ký qua</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="user in users" :key="user.id">
                                <td class="text-muted small">{{ user.id }}</td>
                                <td class="fw-bold">{{ user.fullName }}</td>
                                <td>{{ user.email }}</td>
                                <td>{{ user.phone || '—' }}</td>
                                <td><span class="badge" :class="roleBadge(user.role)">{{ user.role }}</span></td>
                                <td>
                                    <span class="badge bg-light text-dark border">
                                        {{ user.provider === 'GOOGLE' ? '🔵 Google' : '📧 Email' }}
                                    </span>
                                </td>
                                <td>
                                    <button class="btn btn-sm btn-outline-danger" @click="deleteUser(user)"
                                        :disabled="user.role === 'ADMIN'">
                                        Xóa
                                    </button>
                                </td>
                            </tr>
                            <tr v-if="users.length === 0">
                                <td colspan="7" class="text-center text-muted py-3">Không có người dùng</td>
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
import { useAuthStore } from '../../stores/authStore'

const authStore = useAuthStore()
const users = ref([])
const loading = ref(false)

onMounted(() => {
    if (authStore.isAdmin) fetchUsers()
})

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