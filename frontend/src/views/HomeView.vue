<!-- src/views/HomeView.vue -->
<template>
    <div>
        <!-- Hero Banner -->
        <section class="bg-dark text-white py-5">
            <div class="container text-center py-4">
                <h1 class="display-4 fw-bold">Laptop Chính Hãng</h1>
                <p class="lead text-muted">Đa dạng mẫu mã, giá tốt nhất thị trường</p>
                <RouterLink to="/laptops" class="btn btn-primary btn-lg me-3">
                    Xem tất cả sản phẩm
                </RouterLink>
                <RouterLink to="/laptops?categoryId=1" class="btn btn-outline-light btn-lg">
                    Laptop Gaming
                </RouterLink>
            </div>
        </section>

        <div class="container py-5">

            <!-- Danh mục -->
            <section class="mb-5">
                <h2 class="fw-bold mb-4">Danh mục sản phẩm</h2>
                <div v-if="loadingCategories" class="text-center py-3">
                    <div class="spinner-border text-primary"></div>
                </div>
                <div v-else class="row g-3">
                    <div v-for="cat in categories" :key="cat.id" class="col-6 col-md-4 col-lg-2">
                        <RouterLink :to="`/laptops?categoryId=${cat.id}`"
                            class="card text-center text-decoration-none border-0 shadow-sm h-100 p-3 category-card">
                            <div class="fs-2 mb-2">💻</div>
                            <small class="fw-bold text-dark">{{ cat.name }}</small>
                        </RouterLink>
                    </div>
                </div>
            </section>

            <!-- Thương hiệu -->
            <section class="mb-5">
                <h2 class="fw-bold mb-4">Thương hiệu nổi bật</h2>
                <div v-if="loadingBrands" class="text-center py-3">
                    <div class="spinner-border text-primary"></div>
                </div>
                <div v-else class="d-flex flex-wrap gap-3">
                    <RouterLink v-for="brand in brands" :key="brand.id" :to="`/laptops?brandId=${brand.id}`"
                        class="btn btn-outline-secondary">
                        {{ brand.name }}
                    </RouterLink>
                </div>
            </section>

            <!-- Laptop nổi bật -->
            <section>
                <div class="d-flex justify-content-between align-items-center mb-4">
                    <h2 class="fw-bold mb-0">Laptop nổi bật</h2>
                    <RouterLink to="/laptops" class="btn btn-outline-primary btn-sm">
                        Xem tất cả →
                    </RouterLink>
                </div>

                <div v-if="loadingLaptops" class="text-center py-5">
                    <div class="spinner-border text-primary"></div>
                    <p class="mt-2 text-muted">Đang tải sản phẩm...</p>
                </div>

                <div v-else-if="laptops.length === 0" class="text-center py-5 text-muted">
                    Chưa có sản phẩm nào
                </div>

                <div v-else class="row g-4">
                    <div v-for="laptop in laptops" :key="laptop.id" class="col-6 col-md-4 col-lg-3">
                        <LaptopCard :laptop="laptop" />
                    </div>
                </div>
            </section>

        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productApi } from '../api/productApi'
import LaptopCard from '../components/LaptopCard.vue'

const laptops = ref([])
const categories = ref([])
const brands = ref([])

const loadingLaptops = ref(false)
const loadingCategories = ref(false)
const loadingBrands = ref(false)

onMounted(async () => {
    await Promise.all([
        fetchLaptops(),
        fetchCategories(),
        fetchBrands()
    ])
})

async function fetchLaptops() {
    loadingLaptops.value = true
    try {
        const res = await productApi.getLaptops({ size: 8, sort: 'createdAt', direction: 'desc' })
        laptops.value = res.data.data.content
    } catch (e) {
        console.error('Lỗi tải laptop:', e)
    } finally {
        loadingLaptops.value = false
    }
}

async function fetchCategories() {
    loadingCategories.value = true
    try {
        const res = await productApi.getCategories()
        categories.value = res.data.data
    } catch (e) {
        console.error('Lỗi tải category:', e)
    } finally {
        loadingCategories.value = false
    }
}

async function fetchBrands() {
    loadingBrands.value = true
    try {
        const res = await productApi.getBrands()
        brands.value = res.data.data
    } catch (e) {
        console.error('Lỗi tải brand:', e)
    } finally {
        loadingBrands.value = false
    }
}
</script>

<style scoped>
.category-card {
    transition: transform 0.2s;
    cursor: pointer;
}

.category-card:hover {
    transform: translateY(-4px);
}
</style>