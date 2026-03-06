<template>
    <div>
        <div class="d-flex justify-content-between align-items-center mb-3">
            <input v-model="keyword" class="form-control form-control-sm" style="width:250px"
                placeholder="Tìm laptop..." @input="fetchLaptops">
            <button class="btn btn-primary btn-sm" @click="openCreate">+ Thêm laptop</button>
        </div>
        <div class="card border-0 shadow-sm">
            <div class="card-body p-0">
                <div v-if="loading" class="text-center py-4">
                    <div class="spinner-border text-primary"></div>
                </div>
                <div v-else class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>Ảnh</th>
                                <th>Tên laptop</th>
                                <th>Thương hiệu</th>
                                <th>Danh mục</th>
                                <th>Giá từ</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="laptop in laptops" :key="laptop.id">
                                <td><img :src="laptop.thumbnail || '/placeholder.jpg'"
                                        style="width:60px;height:45px;object-fit:cover" class="rounded"></td>
                                <td class="fw-bold">{{ laptop.name }}</td>
                                <td><span class="badge bg-secondary">{{ laptop.brandName }}</span></td>
                                <td>{{ laptop.categoryName }}</td>
                                <td class="text-danger fw-bold">{{ formatPrice(laptop.basePrice) }}</td>
                                <td>
                                    <div class="d-flex gap-1">
                                        <button class="btn btn-sm btn-outline-primary"
                                            @click="openEdit(laptop)">Sửa</button>
                                        <button class="btn btn-sm btn-outline-danger"
                                            @click="deleteLaptop(laptop)">Xóa</button>
                                    </div>
                                </td>
                            </tr>
                            <tr v-if="laptops.length === 0">
                                <td colspan="6" class="text-center text-muted py-3">Không có sản phẩm</td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <!-- Modal thêm/sửa -->
        <div v-if="showForm" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold">{{ editingLaptop ? 'Sửa laptop' : 'Thêm laptop mới' }}</h5>
                        <button class="btn-close" @click="showForm = false"></button>
                    </div>
                    <div class="modal-body">
                        <div class="row g-3">
                            <div class="col-md-6">
                                <label class="form-label fw-bold">Tên laptop *</label>
                                <input v-model="form.name" class="form-control" placeholder="Dell XPS 15">
                            </div>
                            <div class="col-md-3">
                                <label class="form-label fw-bold">Thương hiệu *</label>
                                <select v-model="form.brandId" class="form-select">
                                    <option :value="null">-- Chọn --</option>
                                    <option v-for="b in brands" :key="b.id" :value="b.id">{{ b.name }}</option>
                                </select>
                            </div>
                            <div class="col-md-3">
                                <label class="form-label fw-bold">Danh mục *</label>
                                <select v-model="form.categoryId" class="form-select">
                                    <option :value="null">-- Chọn --</option>
                                    <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
                                </select>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Giá cơ bản *</label>
                                <input v-model.number="form.basePrice" type="number" class="form-control"
                                    placeholder="35000000">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Tấm nền</label>
                                <input v-model="form.panelType" class="form-control" placeholder="IPS, OLED...">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Hệ điều hành</label>
                                <input v-model="form.os" class="form-control" placeholder="Windows 11">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Khối lượng (kg)</label>
                                <input v-model.number="form.weight" type="number" step="0.01" class="form-control">
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Cảm ứng</label>
                                <select v-model="form.isTouchscreen" class="form-select">
                                    <option :value="false">Không</option>
                                    <option :value="true">Có</option>
                                </select>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label fw-bold">Ảnh đại diện (URL)</label>
                                <input v-model="form.thumbnail" class="form-control" placeholder="https://...">
                            </div>
                            <div class="col-12">
                                <label class="form-label fw-bold">Mô tả</label>
                                <textarea v-model="form.description" class="form-control" rows="3"></textarea>
                            </div>
                        </div>
                        <div v-if="formError" class="alert alert-danger mt-3 py-2 small">{{ formError }}</div>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" @click="showForm = false">Hủy</button>
                        <button class="btn btn-primary" @click="saveLaptop" :disabled="saving">
                            <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>
                            {{ saving ? 'Đang lưu...' : 'Lưu' }}
                        </button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api/axios'
import { productApi } from '../../api/productApi'

const laptops = ref([])
const brands = ref([])
const categories = ref([])
const loading = ref(false)
const saving = ref(false)
const showForm = ref(false)
const editingLaptop = ref(null)
const formError = ref('')
const keyword = ref('')

const defaultForm = () => ({ name: '', brandId: null, categoryId: null, basePrice: null, panelType: '', os: '', weight: null, isTouchscreen: false, thumbnail: '', description: '' })
const form = ref(defaultForm())

onMounted(async () => {
    await Promise.all([fetchLaptops(), fetchBrands(), fetchCategories()])
})

async function fetchLaptops() {
    loading.value = true
    try {
        const res = await productApi.getLaptops({ size: 50, keyword: keyword.value || undefined })
        laptops.value = res.data.data.content || []
    } catch (e) { console.error(e) }
    finally { loading.value = false }
}

async function fetchBrands() {
    const res = await api.get('/brands')
    brands.value = res.data.data
}

async function fetchCategories() {
    const res = await api.get('/categories')
    categories.value = res.data.data
}

function openCreate() {
    editingLaptop.value = null
    form.value = defaultForm()
    formError.value = ''
    showForm.value = true
}

function openEdit(laptop) {
    editingLaptop.value = laptop
    form.value = { name: laptop.name, brandId: null, categoryId: null, basePrice: laptop.basePrice, panelType: laptop.panelType || '', os: laptop.os || '', weight: laptop.weight || null, isTouchscreen: laptop.isTouchscreen || false, thumbnail: laptop.thumbnail || '', description: laptop.description || '' }
    formError.value = ''
    showForm.value = true
}

async function saveLaptop() {
    if (!form.value.name || !form.value.basePrice) { formError.value = 'Vui lòng nhập tên và giá'; return }
    saving.value = true
    formError.value = ''
    try {
        if (editingLaptop.value) {
            await api.put('/laptops/' + editingLaptop.value.id, form.value)
        } else {
            await api.post('/laptops', form.value)
        }
        showForm.value = false
        await fetchLaptops()
    } catch (e) {
        formError.value = e.response?.data?.message || 'Có lỗi xảy ra'
    } finally { saving.value = false }
}

async function deleteLaptop(laptop) {
    if (!confirm('Xóa laptop ' + laptop.name + '?')) return
    try {
        await api.delete('/laptops/' + laptop.id)
        await fetchLaptops()
    } catch (e) { alert(e.response?.data?.message || 'Lỗi xóa') }
}

function formatPrice(p) { return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(p) }
</script>