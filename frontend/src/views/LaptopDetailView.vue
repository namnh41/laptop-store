<!-- src/views/LaptopDetailView.vue -->
<template>
    <div class="container py-4">

        <!-- Loading -->
        <div v-if="loading" class="text-center py-5">
            <div class="spinner-border text-primary"></div>
            <p class="mt-2 text-muted">Đang tải sản phẩm...</p>
        </div>

        <!-- Không tìm thấy -->
        <div v-else-if="!laptop" class="text-center py-5">
            <div class="fs-1">😕</div>
            <h4>Không tìm thấy sản phẩm</h4>
            <RouterLink to="/laptops" class="btn btn-primary mt-2">Quay lại</RouterLink>
        </div>

        <div v-else>
            <!-- Breadcrumb -->
            <nav class="mb-3">
                <ol class="breadcrumb">
                    <li class="breadcrumb-item">
                        <RouterLink to="/">Trang chủ</RouterLink>
                    </li>
                    <li class="breadcrumb-item">
                        <RouterLink to="/laptops">Laptop</RouterLink>
                    </li>
                    <li class="breadcrumb-item active">{{ laptop.name }}</li>
                </ol>
            </nav>

            <div class="row g-4">

                <!-- Ảnh sản phẩm -->
                <div class="col-md-5">
                    <div class="card border-0 shadow-sm p-3">
                        <img :src="currentImage || '/placeholder.jpg'" :alt="laptop.name" class="img-fluid rounded"
                            style="height: 350px; object-fit: contain;">
                    </div>

                    <!-- Ảnh thumbnail -->
                    <div v-if="allImages.length > 1" class="d-flex gap-2 mt-2 flex-wrap">
                        <img v-for="(img, i) in allImages" :key="i" :src="img" :alt="`Ảnh ${i + 1}`"
                            class="rounded border cursor-pointer"
                            :class="{ 'border-primary border-2': currentImage === img }"
                            style="width: 64px; height: 64px; object-fit: cover; cursor: pointer"
                            @click="currentImage = img">
                    </div>
                </div>

                <!-- Thông tin sản phẩm -->
                <div class="col-md-7">
                    <span class="badge bg-secondary mb-2">{{ laptop.brandName }}</span>
                    <h2 class="fw-bold">{{ laptop.name }}</h2>
                    <div v-if="laptop.reviewCount" class="d-flex align-items-center gap-2 mb-2">
                        <span class="text-warning">{{ '★'.repeat(Math.round(laptop.avgRating || 0)) }}{{ '☆'.repeat(5 - Math.round(laptop.avgRating || 0)) }}</span>
                        <span class="small text-muted">{{ laptop.avgRating?.toFixed(1) }} ({{ laptop.reviewCount }} đánh giá)</span>
                    </div>

                    <!-- Giá -->
                    <div class="mb-3">
                        <span class="text-danger fw-bold fs-3">
                            {{ formatPrice(selectedVariant?.currentPrice || laptop.basePrice) }}
                        </span>
                        <span v-if="selectedVariant?.salePrice" class="text-muted text-decoration-line-through ms-2">
                            {{ formatPrice(selectedVariant.price) }}
                        </span>
                    </div>

                    <!-- Chọn options theo từng loại -->
                    <div v-for="optionType in optionTypes" :key="optionType" class="mb-3">
                        <label class="fw-bold mb-2">{{ getOptionDisplayName(optionType) }}:</label>
                        <div class="d-flex flex-wrap gap-2">
                            <button v-for="value in getOptionValues(optionType)" :key="value.id" class="btn btn-sm"
                                :class="isOptionSelected(optionType, value.id)
                                    ? 'btn-primary'
                                    : 'btn-outline-secondary'" :disabled="!isOptionAvailable(optionType, value.id)"
                                @click="selectOption(optionType, value.id)">
                                {{ value.value }}
                            </button>
                        </div>
                    </div>

                    <!-- Tồn kho -->
                    <div class="mb-3">
                        <span v-if="selectedVariant" class="small">
                            <span v-if="selectedVariant.stock > 0" class="text-success">
                                ✅ Còn {{ selectedVariant.stock }} sản phẩm
                            </span>
                            <span v-else class="text-danger">❌ Hết hàng</span>
                        </span>
                        <span v-else class="text-muted small">Vui lòng chọn cấu hình</span>
                    </div>

                    <!-- Số lượng -->
                    <div class="mb-3 d-flex align-items-center gap-3">
                        <label class="fw-bold">Số lượng:</label>
                        <div class="input-group" style="width: 130px">
                            <button class="btn btn-outline-secondary" @click="quantity > 1 && quantity--">−</button>
                            <input v-model.number="quantity" type="number" class="form-control text-center" min="1"
                                :max="selectedVariant?.stock || 1">
                            <button class="btn btn-outline-secondary"
                                @click="quantity < (selectedVariant?.stock || 1) && quantity++">+</button>
                        </div>
                    </div>

                    <!-- Nút thêm giỏ hàng -->
                    <div class="d-flex gap-2">
                        <button class="btn btn-primary btn-lg flex-grow-1"
                            :disabled="!selectedVariant || selectedVariant.stock === 0 || addingToCart"
                            @click="handleAddToCart">
                            <span v-if="addingToCart" class="spinner-border spinner-border-sm me-2"></span>
                            🛒 {{ addingToCart ? 'Đang thêm...' : 'Thêm vào giỏ hàng' }}
                        </button>
                        <button class="btn btn-danger btn-lg flex-grow-1"
                            :disabled="!selectedVariant || selectedVariant.stock === 0" @click="handleBuyNow">
                            ⚡ Mua ngay
                        </button>
                    </div>

                    <!-- Toast thông báo -->
                    <div v-if="toast.show" class="alert mt-3"
                        :class="toast.type === 'success' ? 'alert-success' : 'alert-danger'">
                        {{ toast.message }}
                    </div>

                    <!-- Thông số cơ bản -->
                    <div class="mt-4">
                        <hr>
                        <div class="row g-2 small text-muted">
                            <div class="col-6" v-if="laptop.os">
                                💿 <strong>OS:</strong> {{ laptop.os }}
                            </div>
                            <div class="col-6" v-if="laptop.weight">
                                ⚖️ <strong>Khối lượng:</strong> {{ laptop.weight }} kg
                            </div>
                            <div class="col-6" v-if="laptop.panelType">
                                🖥️ <strong>Tấm nền:</strong> {{ laptop.panelType }}
                            </div>
                            <div class="col-6">
                                👆 <strong>Cảm ứng:</strong> {{ laptop.isTouchscreen ? 'Có' : 'Không' }}
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Mô tả sản phẩm -->
            <div class="mt-5" v-if="laptop.description">
                <h4 class="fw-bold border-bottom pb-2">Mô tả sản phẩm</h4>
                <div class="mt-3" style="white-space: pre-line">{{ laptop.description }}</div>
            </div>

            <!-- Đánh giá sản phẩm -->
            <div class="mt-5">
                <h4 class="fw-bold border-bottom pb-2">⭐ Đánh giá sản phẩm</h4>

                <!-- Tóm tắt điểm & phân bố sao -->
                <div v-if="reviewStats && reviewStats.reviewCount > 0" class="review-summary mb-4">
                    <!-- Điểm trung bình -->
                    <div class="review-avg-block">
                        <div class="review-avg-score">{{ reviewStats.avgRating?.toFixed(1) }}</div>
                        <div class="review-avg-stars text-warning">
                            <span v-for="s in 5" :key="s">
                                {{ s <= Math.round(reviewStats.avgRating) ? '★' : '☆' }}
                            </span>
                        </div>
                        <div class="text-muted small">{{ reviewStats.reviewCount }} đánh giá</div>
                    </div>
                    <!-- Phân bố sao -->
                    <div class="review-dist-block">
                        <div v-for="star in [5,4,3,2,1]" :key="star" class="review-dist-row">
                            <button class="review-dist-label"
                                :class="{ active: ratingFilter === star }"
                                @click="setRatingFilter(star)">
                                {{ star }}★
                            </button>
                            <div class="review-dist-bar">
                                <div class="review-dist-fill"
                                    :style="{ width: distPercent(star) + '%' }"></div>
                            </div>
                            <span class="review-dist-count">{{ reviewStats.distribution?.[star] || 0 }}</span>
                        </div>
                    </div>
                </div>

                <!-- Filter + reset -->
                <div v-if="reviewStats && reviewStats.reviewCount > 0" class="mb-3 d-flex align-items-center gap-2 flex-wrap">
                    <span class="small text-muted">Lọc:</span>
                    <button class="btn btn-sm" :class="ratingFilter === null ? 'btn-warning' : 'btn-outline-secondary'"
                        @click="setRatingFilter(null)">Tất cả</button>
                    <button v-for="s in [5,4,3,2,1]" :key="s"
                        class="btn btn-sm"
                        :class="ratingFilter === s ? 'btn-warning' : 'btn-outline-secondary'"
                        @click="setRatingFilter(s)">
                        {{ s }}★
                        <span class="text-muted ms-1" style="font-size:0.7rem">({{ reviewStats.distribution?.[s] || 0 }})</span>
                    </button>
                </div>

                <div v-if="reviewsLoading" class="text-center py-3">
                    <div class="spinner-border spinner-border-sm text-primary"></div>
                </div>
                <div v-else-if="reviews.length === 0" class="text-muted py-3">
                    {{ ratingFilter ? `Chưa có đánh giá ${ratingFilter} sao nào.` : 'Chưa có đánh giá nào. Hãy là người đầu tiên!' }}
                </div>
                <div v-else>
                    <div v-for="r in reviews" :key="r.id" class="review-item">
                        <div class="d-flex justify-content-between align-items-start">
                            <div>
                                <span class="fw-bold small">{{ r.userName }}</span>
                                <span class="text-warning ms-2" style="font-size:1rem">
                                    {{ '★'.repeat(r.rating) }}{{ '☆'.repeat(5 - r.rating) }}
                                </span>
                            </div>
                            <small class="text-muted">{{ formatDate(r.createdAt) }}</small>
                        </div>
                        <p v-if="r.title" class="fw-semibold mb-1 mt-1 small">{{ r.title }}</p>
                        <p v-if="r.content" class="mb-0 text-secondary small">{{ r.content }}</p>
                    </div>

                    <!-- Phân trang đánh giá -->
                    <nav v-if="reviewTotalPages > 1" class="mt-3">
                        <ul class="pagination pagination-sm justify-content-center">
                            <li class="page-item" :class="{ disabled: reviewPage === 0 }">
                                <button class="page-link" @click="loadReviews(reviewPage - 1)">«</button>
                            </li>
                            <li v-for="p in reviewTotalPages" :key="p" class="page-item"
                                :class="{ active: reviewPage === p - 1 }">
                                <button class="page-link" @click="loadReviews(p - 1)">{{ p }}</button>
                            </li>
                            <li class="page-item" :class="{ disabled: reviewPage === reviewTotalPages - 1 }">
                                <button class="page-link" @click="loadReviews(reviewPage + 1)">»</button>
                            </li>
                        </ul>
                    </nav>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { productApi } from '../api/productApi'
import { useCartStore } from '../stores/cartStore'
import api from '../api/axios'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()

const laptop = ref(null)
const loading = ref(false)
const quantity = ref(1)
const addingToCart = ref(false)
const currentImage = ref(null)
const selectedOptions = ref({}) // { "CPU": valueId, "RAM": valueId, ... }
const toast = ref({ show: false, type: '', message: '' })

const reviews = ref([])
const reviewsLoading = ref(false)
const reviewPage = ref(0)
const reviewTotalPages = ref(0)
const reviewStats = ref(null)
const ratingFilter = ref(null)

// Lấy tất cả ảnh (ảnh chung + ảnh variant đang chọn)
const allImages = computed(() => {
    if (!laptop.value) return []
    const images = laptop.value.images || []
    if (selectedVariant.value?.images?.length) {
        return [...selectedVariant.value.images, ...images]
    }
    return images
})

// Lấy danh sách loại option (CPU, RAM, Storage...)
const optionTypes = computed(() => {
    if (!laptop.value?.variants) return []
    const types = new Set()
    laptop.value.variants.forEach(v =>
        v.options?.forEach(o => types.add(o.type))
    )
    return [...types]
})

// Variant đang được chọn (khớp với tất cả options đã chọn)
const selectedVariant = computed(() => {
    if (!laptop.value?.variants) return null
    const selectedCount = Object.keys(selectedOptions.value).length
    if (selectedCount === 0) return null

    return laptop.value.variants.find(variant => {
        return Object.entries(selectedOptions.value).every(([type, valueId]) =>
            variant.options?.some(o => o.type === type && o.id === valueId)
        )
    }) || null
})

onMounted(async () => {
    loading.value = true
    try {
        const res = await productApi.getLaptopBySlug(route.params.slug)
        laptop.value = res.data.data
        currentImage.value = laptop.value.thumbnail || laptop.value.images?.[0] || null
        loadReviews(0)
        loadReviewStats()
    } catch (e) {
        console.error('Lỗi tải laptop:', e)
        laptop.value = null
    } finally {
        loading.value = false
    }
})

async function loadReviews(page) {
    if (!laptop.value) return
    reviewsLoading.value = true
    try {
        const params = { page }
        if (ratingFilter.value) params.rating = ratingFilter.value
        const res = await api.get(`/reviews/laptop/${laptop.value.id}`, { params })
        const data = res.data.data
        reviews.value = data.content || []
        reviewPage.value = data.number || 0
        reviewTotalPages.value = data.totalPages || 0
    } catch { reviews.value = [] }
    finally { reviewsLoading.value = false }
}

async function loadReviewStats() {
    if (!laptop.value) return
    try {
        const res = await api.get(`/reviews/laptop/${laptop.value.id}/stats`)
        reviewStats.value = res.data.data
    } catch { reviewStats.value = null }
}

function setRatingFilter(star) {
    ratingFilter.value = ratingFilter.value === star ? null : star
    loadReviews(0)
}

function distPercent(star) {
    if (!reviewStats.value?.reviewCount) return 0
    const count = reviewStats.value.distribution?.[star] || 0
    return Math.round((count / reviewStats.value.reviewCount) * 100)
}

// Cập nhật ảnh khi chọn variant
watch(selectedVariant, (variant) => {
    if (variant?.images?.length) {
        currentImage.value = variant.images[0]
    }
    quantity.value = 1
})

// Lấy các giá trị của 1 loại option (VD: RAM → [8GB, 16GB, 32GB])
function getOptionValues(type) {
    if (!laptop.value?.variants) return []
    const values = new Map()
    laptop.value.variants.forEach(v =>
        v.options?.filter(o => o.type === type)
            .forEach(o => values.set(o.id, o))
    )
    return [...values.values()]
}

function getOptionDisplayName(type) {
    if (!laptop.value?.variants) return type
    for (const v of laptop.value.variants) {
        const opt = v.options?.find(o => o.type === type)
        if (opt) return opt.displayName
    }
    return type
}

function isOptionSelected(type, valueId) {
    return selectedOptions.value[type] === valueId
}

// Kiểm tra option có hàng không (dựa trên các option đã chọn trước đó)
function isOptionAvailable(type, valueId) {
    if (!laptop.value?.variants) return false
    return laptop.value.variants.some(variant => {
        const hasThisOption = variant.options?.some(o => o.type === type && o.id === valueId)
        if (!hasThisOption) return false

        // Kiểm tra các option khác đã chọn có khớp không
        const otherSelections = Object.entries(selectedOptions.value)
            .filter(([t]) => t !== type)
        return otherSelections.every(([t, id]) =>
            variant.options?.some(o => o.type === t && o.id === id)
        )
    })
}

function selectOption(type, valueId) {
    if (selectedOptions.value[type] === valueId) {
        // Click lại → bỏ chọn
        const newOptions = { ...selectedOptions.value }
        delete newOptions[type]
        selectedOptions.value = newOptions
    } else {
        selectedOptions.value = { ...selectedOptions.value, [type]: valueId }
    }
}

async function handleAddToCart() {
    if (!selectedVariant.value) return
    addingToCart.value = true
    try {
        await cartStore.addToCart(selectedVariant.value.id, quantity.value)
        showToast('success', `Đã thêm ${laptop.value.name} vào giỏ hàng!`)
    } catch (e) {
        showToast('error', e.response?.data?.message || 'Có lỗi xảy ra')
    } finally {
        addingToCart.value = false
    }
}

function handleBuyNow() {
    if (!selectedVariant.value || selectedVariant.value.stock === 0) return
    const variantInfo = selectedVariant.value.options?.map(o => o.value).join(' / ') || ''
    const unitPrice = selectedVariant.value.currentPrice
    const qty = quantity.value
    cartStore.setBuyNow({
        variantId: selectedVariant.value.id,
        laptopName: laptop.value.name,
        variantInfo,
        unitPrice,
        quantity: qty,
        subtotal: unitPrice * qty,
        thumbnail: currentImage.value || laptop.value.thumbnail,
        brandId: laptop.value.brandId ?? null,
        categoryId: laptop.value.categoryId ?? null,
    })
    router.push('/checkout?mode=buynow')
}

function showToast(type, message) {
    toast.value = { show: true, type, message }
    setTimeout(() => toast.value.show = false, 3000)
}

function formatPrice(price) {
    return new Intl.NumberFormat('vi-VN', {
        style: 'currency',
        currency: 'VND'
    }).format(price)
}

function formatDate(d) {
    return new Date(d).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
}
</script>

<style scoped>
/* Review summary */
.review-summary {
    display: flex;
    gap: 32px;
    align-items: flex-start;
    background: #f8f9fa;
    border-radius: 12px;
    padding: 20px 24px;
}

.review-avg-block {
    text-align: center;
    min-width: 90px;
}

.review-avg-score {
    font-size: 3rem;
    font-weight: 700;
    line-height: 1;
    color: #212529;
}

.review-avg-stars {
    font-size: 1.3rem;
    margin: 4px 0;
}

.review-dist-block {
    flex: 1;
}

.review-dist-row {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 6px;
}

.review-dist-label {
    border: none;
    background: none;
    font-size: 0.82rem;
    color: #6c757d;
    cursor: pointer;
    white-space: nowrap;
    padding: 2px 6px;
    border-radius: 4px;
    transition: background 0.1s;
    width: 36px;
    text-align: right;
}

.review-dist-label:hover,
.review-dist-label.active {
    background: #fff3cd;
    color: #856404;
    font-weight: 600;
}

.review-dist-bar {
    flex: 1;
    height: 8px;
    background: #e9ecef;
    border-radius: 4px;
    overflow: hidden;
}

.review-dist-fill {
    height: 100%;
    background: #ffc107;
    border-radius: 4px;
    transition: width 0.4s;
}

.review-dist-count {
    font-size: 0.78rem;
    color: #6c757d;
    min-width: 24px;
    text-align: right;
}

/* Review item */
.review-item {
    padding: 14px 0;
    border-bottom: 1px solid #e9ecef;
}

.review-item:last-child {
    border-bottom: none;
}

@media (max-width: 576px) {
    .review-summary {
        flex-direction: column;
        gap: 16px;
    }
    .review-avg-block {
        display: flex;
        align-items: center;
        gap: 12px;
    }
    .review-avg-score { font-size: 2.2rem; }
}
</style>