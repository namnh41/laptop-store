<!-- src/views/admin/AdminStaff.vue -->
<template>
    <div>
        <div v-if="!authStore.isAdmin" class="alert alert-warning">
            Bạn không có quyền truy cập trang này. Chỉ ADMIN mới có thể quản lý nhân viên.
        </div>
        <template v-else>
        <div class="d-flex justify-content-between align-items-center mb-4">
            <div></div>
            <button class="btn btn-primary" @click="openCreate">+ Thêm nhân viên</button>
        </div>

        <div v-if="fetchError" class="alert alert-danger mb-3">{{ fetchError }}</div>

        <div class="card border-0 shadow-sm">
            <div v-if="loading" class="text-center py-4">
                <div class="spinner-border text-primary"></div>
            </div>
            <div v-else class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>Họ tên</th>
                            <th>Email</th>
                            <th>SĐT</th>
                            <th>Vai trò</th>
                            <th>Trạng thái</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="u in staff" :key="u.id">
                            <td class="fw-bold">{{ u.fullName }}</td>
                            <td>{{ u.email }}</td>
                            <td>{{ u.phone || '—' }}</td>
                            <td>
                                <span class="badge" :class="u.role === 'ADMIN' ? 'bg-danger' : 'bg-warning text-dark'">
                                    {{ u.role }}
                                </span>
                            </td>
                            <td>
                                <span v-if="u.mustChangePassword" class="badge bg-info text-dark">Cần đổi MK</span>
                                <span v-else class="badge bg-success">Hoạt động</span>
                            </td>
                            <td>
                                <div class="d-flex gap-1">
                                    <button class="btn btn-sm btn-outline-primary" @click="openEdit(u)">Sửa</button>
                                    <button class="btn btn-sm btn-outline-secondary" @click="resetPassword(u)"
                                        :disabled="isSelf(u)" title="Đặt lại mật khẩu">🔑</button>
                                    <button v-if="!isSelf(u)" class="btn btn-sm btn-outline-danger"
                                        @click="deleteStaff(u)">Xóa</button>
                                </div>
                            </td>
                        </tr>
                        <tr v-if="staff.length === 0">
                            <td colspan="6" class="text-center text-muted py-3">Không có dữ liệu</td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Create/Edit Modal -->
        <div v-if="modal.open" class="modal fade show d-block" tabindex="-1"
            style="background:rgba(0,0,0,0.5)" @click.self="modal.open = false">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">{{ modal.isEdit ? 'Sửa nhân viên' : 'Thêm nhân viên mới' }}</h5>
                        <button class="btn-close" @click="modal.open = false"></button>
                    </div>
                    <div class="modal-body">
                        <div class="row g-3">
                            <div class="col-12">
                                <label class="form-label">Họ tên <span class="text-danger">*</span></label>
                                <input v-model="modal.form.fullName" type="text" class="form-control">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">Email <span class="text-danger">*</span></label>
                                <input v-model="modal.form.email" type="email" class="form-control"
                                    :disabled="modal.isEdit">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">SĐT</label>
                                <input v-model="modal.form.phone" type="text" class="form-control"
                                    maxlength="10" @input="modal.form.phone = modal.form.phone.replace(/\D/g,'')"
                                    :class="{ 'is-invalid': modal.form.phone && !isValidPhone(modal.form.phone) }"
                                    placeholder="0912345678">
                                <div class="invalid-feedback">SĐT phải 10 số, bắt đầu 03x-09x</div>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label">Vai trò</label>
                                <select v-model="modal.form.role" class="form-select"
                                    :disabled="modal.isEdit && modal.editId === authStore.user?.id">
                                    <option value="STAFF">STAFF</option>
                                    <option value="ADMIN">ADMIN</option>
                                </select>
                                <small v-if="modal.isEdit && modal.editId === authStore.user?.id"
                                    class="text-muted">Không thể thay đổi vai trò của chính mình</small>
                            </div>
                            <div v-if="!modal.isEdit" class="col-md-6">
                                <label class="form-label">Mật khẩu <span class="text-danger">*</span></label>
                                <div class="input-group">
                                    <input v-model="modal.form.password"
                                        :type="modal.showPwd ? 'text' : 'password'"
                                        class="form-control" placeholder="Ít nhất 6 ký tự">
                                    <button class="btn btn-outline-secondary"
                                        @click="modal.showPwd = !modal.showPwd">
                                        {{ modal.showPwd ? '🙈' : '👁️' }}
                                    </button>
                                </div>
                            </div>
                        </div>
                        <div v-if="modal.error" class="alert alert-danger py-2 small mt-3">{{ modal.error }}</div>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" @click="modal.open = false">Đóng</button>
                        <button class="btn btn-primary" @click="saveModal" :disabled="modal.saving">
                            <span v-if="modal.saving" class="spinner-border spinner-border-sm me-1"></span>
                            {{ modal.isEdit ? 'Lưu' : 'Tạo tài khoản' }}
                        </button>
                    </div>
                </div>
            </div>
        </div>
        </template>
    </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import api from '../../api/axios'
import { useAuthStore } from '../../stores/authStore'

const authStore = useAuthStore()
const staff = ref([])
const loading = ref(false)
const fetchError = ref('')

const modal = reactive({
    open: false,
    isEdit: false,
    saving: false,
    error: '',
    showPwd: false,
    editId: null,
    form: { fullName: '', email: '', phone: '', role: 'STAFF', password: '' }
})

onMounted(() => { if (authStore.isAdmin) fetchStaff() })

async function fetchStaff() {
    loading.value = true
    fetchError.value = ''
    try {
        const res = await api.get('/users/staff')
        staff.value = res.data.data || []
    } catch (e) {
        fetchError.value = e.response?.data?.message || 'Không thể tải danh sách nhân viên'
        console.error(e)
    } finally { loading.value = false }
}

function openCreate() {
    modal.isEdit = false
    modal.editId = null
    modal.error = ''
    modal.showPwd = false
    modal.form = { fullName: '', email: '', phone: '', role: 'STAFF', password: '' }
    modal.open = true
}

function isValidPhone(p) {
    if (!p) return true // phone is optional
    return /^0[3-9]\d{8}$/.test(p.replace(/[\s-]/g, ''))
}

function isSelf(u) {
    return u.id === authStore.user?.id
}

function openEdit(u) {
    modal.isEdit = true
    modal.editId = u.id
    modal.error = ''
    modal.form = { fullName: u.fullName, email: u.email, phone: u.phone || '', role: u.role, password: '' }
    modal.open = true
}

async function saveModal() {
    if (!modal.form.fullName.trim()) { modal.error = 'Vui lòng nhập họ tên'; return }
    if (!modal.isEdit && (!modal.form.email.trim() || !modal.form.password.trim())) {
        modal.error = 'Vui lòng nhập đầy đủ email và mật khẩu'; return
    }
    if (modal.form.phone && !isValidPhone(modal.form.phone)) {
        modal.error = 'Số điện thoại không hợp lệ (phải 10 số, bắt đầu 03x-09x)'; return
    }
    if (modal.isEdit && modal.editId === authStore.user?.id && modal.form.role !== 'ADMIN') {
        modal.error = 'Không thể thay đổi vai trò của chính mình'; return
    }
    modal.saving = true
    modal.error = ''
    try {
        if (modal.isEdit) {
            await api.put(`/users/staff/${modal.editId}`, {
                fullName: modal.form.fullName,
                phone: modal.form.phone,
                role: modal.form.role
            })
        } else {
            await api.post('/users/staff', modal.form)
        }
        modal.open = false
        await fetchStaff()
    } catch (e) {
        modal.error = e.response?.data?.message || 'Có lỗi xảy ra'
    } finally {
        modal.saving = false
    }
}

async function resetPassword(u) {
    if (!confirm(`Đặt lại mật khẩu cho ${u.fullName} và gửi email?`)) return
    try {
        await api.post(`/users/staff/${u.id}/reset-password`)
        alert('Đã gửi mật khẩu mới qua email của nhân viên')
        await fetchStaff()
    } catch (e) { alert(e.response?.data?.message || 'Lỗi') }
}

async function deleteStaff(u) {
    if (isSelf(u)) { alert('Không thể xóa tài khoản của chính mình'); return }
    if (u.role === 'ADMIN') {
        const adminCount = staff.value.filter(s => s.role === 'ADMIN').length
        if (adminCount <= 1) { alert('Không thể xóa Admin duy nhất còn lại trong hệ thống'); return }
    }
    if (!confirm(`Xóa nhân viên ${u.fullName}?`)) return
    try {
        await api.delete(`/users/staff/${u.id}`)
        await fetchStaff()
    } catch (e) { alert(e.response?.data?.message || 'Lỗi xóa') }
}
</script>
