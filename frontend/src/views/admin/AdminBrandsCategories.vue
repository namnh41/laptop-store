<!-- src/views/admin/AdminBrandsCategories.vue -->
<template>
    <div class="row g-4">

        <!-- Thương hiệu -->
        <div class="col-md-6">
            <div class="card border-0 shadow-sm">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h6 class="fw-bold mb-0">🏷️ Thương hiệu</h6>
                        <button class="btn btn-primary btn-sm" @click="openBrandForm()">+ Thêm</button>
                    </div>

                    <div v-if="loadingBrands" class="text-center py-3">
                        <div class="spinner-border spinner-border-sm text-primary"></div>
                    </div>
                    <table v-else class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>Tên</th>
                                <th>Slug</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="brand in brands" :key="brand.id">
                                <td class="fw-bold d-flex align-items-center gap-2">
                                    <img v-if="brand.logoUrl" :src="brand.logoUrl" :alt="brand.name"
                                        style="height:20px;width:20px;object-fit:contain">
                                    {{ brand.name }}
                                </td>
                                <td class="text-muted small">{{ brand.slug }}</td>
                                <td>
                                    <div class="d-flex gap-1">
                                        <button class="btn btn-sm btn-outline-primary"
                                            @click="openBrandForm(brand)">Sửa</button>
                                        <button class="btn btn-sm btn-outline-danger"
                                            @click="deleteBrand(brand)">Xóa</button>
                                    </div>
                                </td>
                            </tr>
                            <tr v-if="brands.length === 0">
                                <td colspan="3" class="text-center text-muted py-3">Chưa có thương hiệu</td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <!-- Danh mục -->
        <div class="col-md-6">
            <div class="card border-0 shadow-sm">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h6 class="fw-bold mb-0">📂 Danh mục</h6>
                        <button class="btn btn-primary btn-sm" @click="openCategoryForm()">+ Thêm</button>
                    </div>

                    <div v-if="loadingCategories" class="text-center py-3">
                        <div class="spinner-border spinner-border-sm text-primary"></div>
                    </div>
                    <table v-else class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>Tên</th>
                                <th>Slug</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="cat in categories" :key="cat.id">
                                <td class="fw-bold">{{ cat.name }}</td>
                                <td class="text-muted small">{{ cat.slug }}</td>
                                <td>
                                    <div class="d-flex gap-1">
                                        <button class="btn btn-sm btn-outline-primary"
                                            @click="openCategoryForm(cat)">Sửa</button>
                                        <button class="btn btn-sm btn-outline-danger"
                                            @click="deleteCategory(cat)">Xóa</button>
                                    </div>
                                </td>
                            </tr>
                            <tr v-if="categories.length === 0">
                                <td colspan="3" class="text-center text-muted py-3">Chưa có danh mục</td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <!-- Modal Brand -->
        <div v-if="showBrandForm" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold">
                            {{ editingBrand ? 'Sửa thương hiệu' : 'Thêm thương hiệu' }}
                        </h5>
                        <button class="btn-close" @click="showBrandForm = false"></button>
                    </div>
                    <div class="modal-body">
                        <div class="mb-3">
                            <label class="form-label fw-bold">Tên thương hiệu *</label>
                            <input v-model="brandForm.name" class="form-control" placeholder="Dell, HP, Asus..."
                                @input="autoSlug('brand')">
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-bold">Slug</label>
                            <input v-model="brandForm.slug" class="form-control bg-light" readonly>
                        </div>
                        <!-- <div class="mb-3">
                            <label class="form-label fw-bold">URL Logo</label>
                            <input v-model="brandForm.logoUrl" class="form-control"
                                placeholder="https://cdn.simpleicons.org/dell/000000">
                            <div class="form-text">Để trống sẽ tự dùng Simple Icons theo slug. <a
                                    href="https://simpleicons.org" target="_blank">Tìm icon tại simpleicons.org</a>
                            </div>
                            <div v-if="brandForm.logoUrl" class="mt-2">
                                <img :src="brandForm.logoUrl" alt="preview"
                                    style="height:32px;object-fit:contain;border:1px solid #dee2e6;padding:4px;border-radius:4px">
                            </div>
                        </div>
                        <div v-if="brandError" class="alert alert-danger py-2 small">{{ brandError }}</div> -->
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" @click="showBrandForm = false">Hủy</button>
                        <button class="btn btn-primary" @click="saveBrand" :disabled="savingBrand">
                            <span v-if="savingBrand" class="spinner-border spinner-border-sm me-1"></span>
                            {{ savingBrand ? 'Đang lưu...' : 'Lưu' }}
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- Modal Category -->
        <div v-if="showCategoryForm" class="modal d-block" style="background:rgba(0,0,0,0.5)">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content border-0">
                    <div class="modal-header">
                        <h5 class="modal-title fw-bold">
                            {{ editingCategory ? 'Sửa danh mục' : 'Thêm danh mục' }}
                        </h5>
                        <button class="btn-close" @click="showCategoryForm = false"></button>
                    </div>
                    <div class="modal-body">
                        <div class="mb-3">
                            <label class="form-label fw-bold">Tên danh mục *</label>
                            <input v-model="categoryForm.name" class="form-control"
                                placeholder="Laptop Gaming, Văn phòng..." @input="autoSlug('category')">
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-bold">Slug</label>
                            <input v-model="categoryForm.slug" class="form-control bg-light" readonly>
                        </div>
                        <!-- <div class="mb-3">
                            <label class="form-label fw-bold">Thứ tự hiển thị</label>
                            <input v-model.number="categoryForm.sortOrder" type="number" class="form-control"
                                placeholder="1, 2, 3...">
                        </div> -->
                        <div v-if="categoryError" class="alert alert-danger py-2 small">{{ categoryError }}</div>
                    </div>
                    <div class="modal-footer">
                        <button class="btn btn-secondary" @click="showCategoryForm = false">Hủy</button>
                        <button class="btn btn-primary" @click="saveCategory" :disabled="savingCategory">
                            <span v-if="savingCategory" class="spinner-border spinner-border-sm me-1"></span>
                            {{ savingCategory ? 'Đang lưu...' : 'Lưu' }}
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

const brands = ref([])
const categories = ref([])

const loadingBrands = ref(false)
const loadingCategories = ref(false)

const showBrandForm = ref(false)
const showCategoryForm = ref(false)

const editingBrand = ref(null)
const editingCategory = ref(null)

const savingBrand = ref(false)
const savingCategory = ref(false)

const brandError = ref('')
const categoryError = ref('')

const brandForm = ref({ name: '', slug: '', logoUrl: '' })
const categoryForm = ref({ name: '', slug: '', sortOrder: 1 })

onMounted(() => {
    fetchBrands()
    fetchCategories()
})

async function fetchBrands() {
    loadingBrands.value = true
    try {
        const res = await api.get('/brands')
        brands.value = res.data.data || []
    } catch (e) { console.error(e) }
    finally { loadingBrands.value = false }
}

async function fetchCategories() {
    loadingCategories.value = true
    try {
        const res = await api.get('/categories')
        categories.value = res.data.data || []
    } catch (e) { console.error(e) }
    finally { loadingCategories.value = false }
}

// ==================== BRAND ====================
function openBrandForm(brand = null) {
    editingBrand.value = brand
    brandForm.value = brand ? { name: brand.name, slug: brand.slug, logoUrl: brand.logoUrl || '' } : { name: '', slug: '', logoUrl: '' }
    brandError.value = ''
    showBrandForm.value = true
}

async function saveBrand() {
    if (!brandForm.value.name || !brandForm.value.slug) {
        brandError.value = 'Vui lòng nhập đầy đủ thông tin'
        return
    }
    savingBrand.value = true
    brandError.value = ''
    try {
        if (editingBrand.value) {
            await api.put('/brands/' + editingBrand.value.id, brandForm.value)
        } else {
            await api.post('/brands', brandForm.value)
        }
        showBrandForm.value = false
        await fetchBrands()
    } catch (e) {
        brandError.value = e.response?.data?.message || 'Có lỗi xảy ra'
    } finally { savingBrand.value = false }
}

async function deleteBrand(brand) {
    if (!confirm('Xóa thương hiệu ' + brand.name + '?')) return
    try {
        await api.delete('/brands/' + brand.id)
        await fetchBrands()
    } catch (e) {
        alert(e.response?.data?.message || 'Lỗi xóa thương hiệu')
    }
}

// ==================== CATEGORY ====================
function openCategoryForm(cat = null) {
    editingCategory.value = cat
    categoryForm.value = cat ? { name: cat.name, slug: cat.slug, sortOrder: cat.sortOrder || 1 } : { name: '', slug: '', sortOrder: 1 }
    categoryError.value = ''
    showCategoryForm.value = true
}

async function saveCategory() {
    if (!categoryForm.value.name || !categoryForm.value.slug) {
        categoryError.value = 'Vui lòng nhập đầy đủ thông tin'
        return
    }
    savingCategory.value = true
    categoryError.value = ''
    try {
        if (editingCategory.value) {
            await api.put('/categories/' + editingCategory.value.id, categoryForm.value)
        } else {
            await api.post('/categories', categoryForm.value)
        }
        showCategoryForm.value = false
        await fetchCategories()
    } catch (e) {
        categoryError.value = e.response?.data?.message || 'Có lỗi xảy ra'
    } finally { savingCategory.value = false }
}

async function deleteCategory(cat) {
    if (!confirm('Xóa danh mục ' + cat.name + '?')) return
    try {
        await api.delete('/categories/' + cat.id)
        await fetchCategories()
    } catch (e) {
        alert(e.response?.data?.message || 'Lỗi xóa danh mục')
    }
}

// ==================== AUTO SLUG ====================
function autoSlug(type) {
    const name = type === 'brand' ? brandForm.value.name : categoryForm.value.name
    const slug = name.toLowerCase()
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .replace(/đ/g, 'd')
        .replace(/[^a-z0-9\s-]/g, '')
        .trim()
        .replace(/\s+/g, '-')

    if (type === 'brand') {
        brandForm.value.slug = slug
    } else {
        categoryForm.value.slug = slug
    }
}
</script>