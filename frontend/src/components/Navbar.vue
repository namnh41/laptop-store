<!-- src/components/Navbar.vue -->
<template>
    <nav class="brix-nav sticky-top" style="z-index: 1030">
        <div class="container-fluid px-3 px-lg-4">
            <div class="d-flex align-items-center gap-3 w-100">

                <!-- Logo -->
                <RouterLink class="brix-logo flex-shrink-0" to="/">
                    <img src="/logo.svg" alt="BRIX" style="height: 36px">
                </RouterLink>

                <!-- Danh mục mega dropdown -->
                <div class="dropdown flex-shrink-0 d-none d-lg-block">
                    <button class="btn brix-cat-btn dropdown-toggle" type="button" data-bs-toggle="dropdown"
                        data-bs-auto-close="true" aria-expanded="false">
                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor"
                            viewBox="0 0 16 16" class="me-1">
                            <path fill-rule="evenodd"
                                d="M2.5 12a.5.5 0 0 1 .5-.5h10a.5.5 0 0 1 0 1H3a.5.5 0 0 1-.5-.5zm0-4a.5.5 0 0 1 .5-.5h10a.5.5 0 0 1 0 1H3a.5.5 0 0 1-.5-.5zm0-4a.5.5 0 0 1 .5-.5h10a.5.5 0 0 1 0 1H3a.5.5 0 0 1-.5-.5z" />
                        </svg>
                        Danh mục
                    </button>
                    <div class="dropdown-menu mega-menu p-3">
                        <div class="row g-0" style="min-width: 520px">
                            <!-- Theo nhu cầu -->
                            <div class="col-6 pe-3 border-end">
                                <div class="mega-section-title">Theo nhu cầu</div>
                                <template v-if="categories.length">
                                    <RouterLink v-for="cat in categories" :key="cat.id"
                                        :to="`/laptops?categoryId=${cat.id}`"
                                        class="mega-item" @click="closeMegaMenu">
                                        <span class="mega-icon">{{ getCatIcon(cat.name) }}</span>
                                        {{ cat.name }}
                                    </RouterLink>
                                </template>
                                <template v-else>
                                    <RouterLink to="/laptops?categoryId=1" class="mega-item" @click="closeMegaMenu">
                                        <span class="mega-icon">🎮</span>Laptop Gaming
                                    </RouterLink>
                                    <RouterLink to="/laptops?categoryId=2" class="mega-item" @click="closeMegaMenu">
                                        <span class="mega-icon">💼</span>Văn phòng
                                    </RouterLink>
                                    <RouterLink to="/laptops?categoryId=3" class="mega-item" @click="closeMegaMenu">
                                        <span class="mega-icon">🎨</span>Đồ họa - Kỹ thuật
                                    </RouterLink>
                                    <RouterLink to="/laptops?categoryId=4" class="mega-item" @click="closeMegaMenu">
                                        <span class="mega-icon">🎓</span>Học sinh - Sinh viên
                                    </RouterLink>
                                    <RouterLink to="/laptops?categoryId=5" class="mega-item" @click="closeMegaMenu">
                                        <span class="mega-icon">✨</span>Ultrabook - Sang trọng
                                    </RouterLink>
                                </template>
                            </div>
                            <!-- Theo thương hiệu -->
                            <div class="col-6 ps-3">
                                <div class="mega-section-title">Theo thương hiệu</div>
                                <template v-if="brands.length">
                                    <RouterLink v-for="brand in brands.slice(0, 8)" :key="brand.id"
                                        :to="`/laptops?brandId=${brand.id}`"
                                        class="mega-item" @click="closeMegaMenu">
                                        <span class="mega-icon">{{ getBrandIcon(brand.name) }}</span>
                                        {{ brand.name }}
                                    </RouterLink>
                                </template>
                                <template v-else>
                                    <RouterLink to="/laptops?keyword=Dell" class="mega-item" @click="closeMegaMenu">
                                        <span class="mega-icon">🖥️</span>Dell
                                    </RouterLink>
                                    <RouterLink to="/laptops?keyword=Apple" class="mega-item" @click="closeMegaMenu">
                                        <span class="mega-icon">🍎</span>Apple (MacBook)
                                    </RouterLink>
                                    <RouterLink to="/laptops?keyword=Asus" class="mega-item" @click="closeMegaMenu">
                                        <span class="mega-icon">🔷</span>Asus
                                    </RouterLink>
                                    <RouterLink to="/laptops?keyword=HP" class="mega-item" @click="closeMegaMenu">
                                        <span class="mega-icon">🔵</span>HP
                                    </RouterLink>
                                    <RouterLink to="/laptops?keyword=Lenovo" class="mega-item" @click="closeMegaMenu">
                                        <span class="mega-icon">🟥</span>Lenovo
                                    </RouterLink>
                                    <RouterLink to="/laptops?keyword=Acer" class="mega-item" @click="closeMegaMenu">
                                        <span class="mega-icon">🟩</span>Acer
                                    </RouterLink>
                                </template>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Search bar -->
                <form class="d-flex flex-grow-1" @submit.prevent="search" style="max-width: 500px">
                    <div class="input-group">
                        <input v-model="keyword" class="form-control brix-search-input" type="search"
                            placeholder="Tìm kiếm theo tên máy, thương hiệu (Dell, HP, Asus)...">
                        <button class="btn btn-primary px-3" type="submit">
                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor"
                                viewBox="0 0 16 16">
                                <path
                                    d="M11.742 10.344a6.5 6.5 0 1 0-1.397 1.398h-.001c.03.04.062.078.098.115l3.85 3.85a1 1 0 0 0 1.415-1.414l-3.85-3.85a1.007 1.007 0 0 0-.115-.099zm-5.242 1.156a5.5 5.5 0 1 1 0-11 5.5 5.5 0 0 1 0 11z" />
                            </svg>
                        </button>
                    </div>
                </form>

                <!-- Right icons -->
                <ul class="navbar-nav flex-row align-items-center gap-1 ms-auto flex-shrink-0">
                    <!-- Giỏ hàng -->
                    <li class="nav-item">
                        <RouterLink class="brix-icon-btn position-relative" to="/cart" title="Giỏ hàng">
                            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" fill="currentColor"
                                viewBox="0 0 16 16">
                                <path
                                    d="M0 1.5A.5.5 0 0 1 .5 1H2a.5.5 0 0 1 .485.379L2.89 3H14.5a.5.5 0 0 1 .491.592l-1.5 8A.5.5 0 0 1 13 12H4a.5.5 0 0 1-.491-.408L2.01 3H.5a.5.5 0 0 1-.5-.5zM3.102 4l1.313 7h8.17l1.313-7H3.102zM5 12a2 2 0 1 0 0 4 2 2 0 0 0 0-4zm7 0a2 2 0 1 0 0 4 2 2 0 0 0 0-4zM5 13a1 1 0 1 1 0 2 1 1 0 0 1 0-2zm7 0a1 1 0 1 1 0 2 1 1 0 0 1 0-2z" />
                            </svg>
                            <span v-if="cartStore.totalItems > 0"
                                class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger"
                                style="font-size: 10px; min-width: 18px">
                                {{ cartStore.totalItems }}
                            </span>
                        </RouterLink>
                    </li>

                    <!-- Chưa đăng nhập -->
                    <template v-if="!authStore.isLoggedIn">
                        <li class="nav-item d-none d-md-block">
                            <RouterLink class="btn btn-outline-light btn-sm" to="/login">
                                Đăng nhập
                            </RouterLink>
                        </li>
                        <li class="nav-item d-none d-md-block">
                            <RouterLink class="btn btn-primary btn-sm" to="/register">
                                Đăng ký
                            </RouterLink>
                        </li>
                        <li class="nav-item d-md-none">
                            <RouterLink class="brix-icon-btn" to="/login" title="Đăng nhập">
                                <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" fill="currentColor"
                                    viewBox="0 0 16 16">
                                    <path
                                        d="M8 8a3 3 0 1 0 0-6 3 3 0 0 0 0 6zm2-3a2 2 0 1 1-4 0 2 2 0 0 1 4 0zm4 8c0 1-1 1-1 1H3s-1 0-1-1 1-4 6-4 6 3 6 4zm-1-.004c-.001-.246-.154-.986-.832-1.664C11.516 10.68 10.289 10 8 10c-2.29 0-3.516.68-4.168 1.332-.678.678-.83 1.418-.832 1.664h10z" />
                                </svg>
                            </RouterLink>
                        </li>
                    </template>

                    <!-- Đã đăng nhập -->
                    <template v-else>
                        <li class="nav-item dropdown">
                            <a class="brix-user-btn dropdown-toggle" href="#" data-bs-toggle="dropdown">
                                <img v-if="authStore.user?.avatarUrl" :src="resolveAvatarUrl(authStore.user.avatarUrl)"
                                    class="brix-avatar" alt="avatar">
                                <span v-else class="brix-avatar brix-avatar-text">
                                    {{ authStore.user?.fullName?.charAt(0)?.toUpperCase() || '?' }}
                                </span>
                                <span class="d-none d-lg-inline ms-1 brix-username">{{ authStore.user?.fullName }}</span>
                            </a>
                            <ul class="dropdown-menu dropdown-menu-end">
                                <li class="dropdown-header small text-muted px-3 py-1">
                                    {{ authStore.user?.email }}
                                </li>
                                <li>
                                    <RouterLink class="dropdown-item" to="/profile">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14"
                                            fill="currentColor" viewBox="0 0 16 16" class="me-2">
                                            <path
                                                d="M8 8a3 3 0 1 0 0-6 3 3 0 0 0 0 6zm2-3a2 2 0 1 1-4 0 2 2 0 0 1 4 0zm4 8c0 1-1 1-1 1H3s-1 0-1-1 1-4 6-4 6 3 6 4z" />
                                        </svg>
                                        Hồ sơ cá nhân
                                    </RouterLink>
                                </li>
                                <li>
                                    <RouterLink class="dropdown-item" to="/orders">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14"
                                            fill="currentColor" viewBox="0 0 16 16" class="me-2">
                                            <path
                                                d="M14 2a1 1 0 0 1 1 1v2a1 1 0 0 1-1 1v7.5a1.5 1.5 0 0 1-1.5 1.5h-9A1.5 1.5 0 0 1 2 13.5V6a1 1 0 0 1-1-1V3a1 1 0 0 1 1-1h12zM2.5 6v7.5a.5.5 0 0 0 .5.5h9a.5.5 0 0 0 .5-.5V6h-10zM13 5a.5.5 0 0 0 .5-.5V3.5h-11V4.5A.5.5 0 0 0 3 5h10zM5 7.5a.5.5 0 0 1 .5-.5h5a.5.5 0 0 1 0 1h-5a.5.5 0 0 1-.5-.5z" />
                                        </svg>
                                        Đơn hàng của tôi
                                    </RouterLink>
                                </li>
                                <li>
                                    <RouterLink class="dropdown-item" to="/my-returns">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14"
                                            fill="currentColor" viewBox="0 0 16 16" class="me-2">
                                            <path fill-rule="evenodd"
                                                d="M8 3a5 5 0 1 1-4.546 2.914.5.5 0 0 0-.908-.417A6 6 0 1 0 8 2v1z" />
                                            <path
                                                d="M8 4.466V.534a.25.25 0 0 0-.41-.192L5.23 2.308a.25.25 0 0 0 0 .384l2.36 1.966A.25.25 0 0 0 8 4.466z" />
                                        </svg>
                                        Đơn trả hàng
                                    </RouterLink>
                                </li>
                                <li v-if="authStore.isAdminOrStaff">
                                    <RouterLink class="dropdown-item" to="/admin">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14"
                                            fill="currentColor" viewBox="0 0 16 16" class="me-2">
                                            <path
                                                d="M6.5 1A1.5 1.5 0 0 0 5 2.5V3H1.5A1.5 1.5 0 0 0 0 4.5v8A1.5 1.5 0 0 0 1.5 14h13a1.5 1.5 0 0 0 1.5-1.5v-8A1.5 1.5 0 0 0 14.5 3H11v-.5A1.5 1.5 0 0 0 9.5 1h-3zm0 1h3a.5.5 0 0 1 .5.5V3H6v-.5a.5.5 0 0 1 .5-.5z" />
                                        </svg>
                                        Quản trị
                                    </RouterLink>
                                </li>
                                <li>
                                    <hr class="dropdown-divider">
                                </li>
                                <li>
                                    <button class="dropdown-item text-danger" @click="handleLogout">
                                        <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14"
                                            fill="currentColor" viewBox="0 0 16 16" class="me-2">
                                            <path fill-rule="evenodd"
                                                d="M10 12.5a.5.5 0 0 1-.5.5h-8a.5.5 0 0 1-.5-.5v-9a.5.5 0 0 1 .5-.5h8a.5.5 0 0 1 .5.5v2a.5.5 0 0 0 1 0v-2A1.5 1.5 0 0 0 9.5 2h-8A1.5 1.5 0 0 0 0 3.5v9A1.5 1.5 0 0 0 1.5 14h8a1.5 1.5 0 0 0 1.5-1.5v-2a.5.5 0 0 0-1 0v2z" />
                                            <path fill-rule="evenodd"
                                                d="M15.854 8.354a.5.5 0 0 0 0-.708l-3-3a.5.5 0 0 0-.708.708L14.293 7.5H5.5a.5.5 0 0 0 0 1h8.793l-2.147 2.146a.5.5 0 0 0 .708.708l3-3z" />
                                        </svg>
                                        Đăng xuất
                                    </button>
                                </li>
                            </ul>
                        </li>
                    </template>

                    <!-- Mobile: Hamburger -->
                    <li class="nav-item d-lg-none">
                        <button class="brix-icon-btn" type="button" data-bs-toggle="offcanvas"
                            data-bs-target="#mobileMenu">
                            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" fill="currentColor"
                                viewBox="0 0 16 16">
                                <path fill-rule="evenodd"
                                    d="M2.5 12a.5.5 0 0 1 .5-.5h10a.5.5 0 0 1 0 1H3a.5.5 0 0 1-.5-.5zm0-4a.5.5 0 0 1 .5-.5h10a.5.5 0 0 1 0 1H3a.5.5 0 0 1-.5-.5zm0-4a.5.5 0 0 1 .5-.5h10a.5.5 0 0 1 0 1H3a.5.5 0 0 1-.5-.5z" />
                            </svg>
                        </button>
                    </li>
                </ul>
            </div>
        </div>
    </nav>

    <!-- Mobile offcanvas menu -->
    <div class="offcanvas offcanvas-end" tabindex="-1" id="mobileMenu" style="background: #1a1a2e; color: white">
        <div class="offcanvas-header border-bottom border-secondary">
            <h5 class="offcanvas-title text-white fw-bold">BRIX</h5>
            <button type="button" class="btn-close btn-close-white" data-bs-dismiss="offcanvas"></button>
        </div>
        <div class="offcanvas-body p-0">
            <!-- Mobile search -->
            <div class="p-3 border-bottom border-secondary">
                <form @submit.prevent="searchMobile">
                    <div class="input-group">
                        <input v-model="keywordMobile" class="form-control" type="search"
                            placeholder="Tìm kiếm...">
                        <button class="btn btn-primary" type="submit">Tìm</button>
                    </div>
                </form>
            </div>
            <!-- Mobile nav links -->
            <div class="p-3">
                <p class="text-muted small text-uppercase fw-bold mb-2">Theo nhu cầu</p>
                <template v-if="categories.length">
                    <RouterLink v-for="cat in categories" :key="cat.id" :to="`/laptops?categoryId=${cat.id}`"
                        class="d-flex align-items-center gap-2 py-2 text-decoration-none text-white"
                        data-bs-dismiss="offcanvas">
                        <span>{{ getCatIcon(cat.name) }}</span> {{ cat.name }}
                    </RouterLink>
                </template>
                <hr class="border-secondary">
                <p class="text-muted small text-uppercase fw-bold mb-2">Thương hiệu</p>
                <template v-if="brands.length">
                    <RouterLink v-for="brand in brands.slice(0, 6)" :key="brand.id"
                        :to="`/laptops?brandId=${brand.id}`"
                        class="d-flex align-items-center gap-2 py-2 text-decoration-none text-white"
                        data-bs-dismiss="offcanvas">
                        <span>{{ getBrandIcon(brand.name) }}</span> {{ brand.name }}
                    </RouterLink>
                </template>
                <hr class="border-secondary">
                <RouterLink to="/cart" class="d-flex align-items-center gap-2 py-2 text-decoration-none text-white"
                    data-bs-dismiss="offcanvas">
                    🛒 Giỏ hàng
                    <span v-if="cartStore.totalItems > 0" class="badge bg-danger ms-1">{{ cartStore.totalItems }}</span>
                </RouterLink>
                <template v-if="!authStore.isLoggedIn">
                    <RouterLink to="/login"
                        class="d-flex align-items-center gap-2 py-2 text-decoration-none text-white"
                        data-bs-dismiss="offcanvas">
                        👤 Đăng nhập
                    </RouterLink>
                </template>
                <template v-else>
                    <RouterLink to="/orders"
                        class="d-flex align-items-center gap-2 py-2 text-decoration-none text-white"
                        data-bs-dismiss="offcanvas">
                        📦 Đơn hàng của tôi
                    </RouterLink>
                    <RouterLink to="/profile"
                        class="d-flex align-items-center gap-2 py-2 text-decoration-none text-white"
                        data-bs-dismiss="offcanvas">
                        ⚙️ Hồ sơ cá nhân
                    </RouterLink>
                    <button
                        class="d-flex align-items-center gap-2 py-2 text-decoration-none text-danger bg-transparent border-0 w-100 text-start"
                        @click="handleLogout" data-bs-dismiss="offcanvas">
                        🚪 Đăng xuất
                    </button>
                </template>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/authStore'
import { useCartStore } from '../stores/cartStore'
import { productApi } from '../api/productApi'

const BACKEND = import.meta.env.VITE_API_URL || 'http://localhost:8080'
function resolveAvatarUrl(url) {
    if (!url) return null
    if (url.startsWith('http')) return url
    return `${BACKEND}${url}`
}

const router = useRouter()
const authStore = useAuthStore()
const cartStore = useCartStore()
const keyword = ref('')
const keywordMobile = ref('')

const brands = ref([])
const categories = ref([])

onMounted(async () => {
    try {
        const [bRes, cRes] = await Promise.all([productApi.getBrands(), productApi.getCategories()])
        brands.value = bRes.data.data || bRes.data || []
        categories.value = cRes.data.data || cRes.data || []
    } catch { }
})

const catIcons = {
    gaming: '🎮', 'game': '🎮', 'văn phòng': '💼', 'office': '💼',
    'đồ họa': '🎨', 'kỹ thuật': '🎨', 'học sinh': '🎓', 'sinh viên': '🎓',
    'ultrabook': '✨', 'sang trọng': '✨', 'mỏng': '✨',
}

function getCatIcon(name) {
    const lower = name.toLowerCase()
    for (const [key, icon] of Object.entries(catIcons)) {
        if (lower.includes(key)) return icon
    }
    return '💻'
}

function getBrandIcon(name) {
    const lower = name.toLowerCase()
    if (lower.includes('apple') || lower.includes('mac')) return '🍎'
    if (lower.includes('asus')) return '🔷'
    if (lower.includes('dell')) return '🖥️'
    if (lower.includes('hp')) return '🔵'
    if (lower.includes('lenovo')) return '🟥'
    if (lower.includes('acer')) return '🟩'
    if (lower.includes('msi')) return '🔴'
    if (lower.includes('lg')) return '⬛'
    return '🏷️'
}

function search() {
    if (keyword.value.trim()) {
        router.push({ name: 'LaptopList', query: { keyword: keyword.value } })
        keyword.value = ''
    }
}

function searchMobile() {
    if (keywordMobile.value.trim()) {
        router.push({ name: 'LaptopList', query: { keyword: keywordMobile.value } })
        keywordMobile.value = ''
    }
}

function closeMegaMenu() {
    document.querySelectorAll('.dropdown-menu.show').forEach(m => m.classList.remove('show'))
    document.querySelectorAll('[data-bs-toggle="dropdown"].show').forEach(b => b.classList.remove('show'))
    document.querySelectorAll('.dropdown.show').forEach(d => d.classList.remove('show'))
}

async function handleLogout() {
    await authStore.logout()
    router.push({ name: 'Home' })
}
</script>

<style scoped>
.brix-nav {
    background: #0f172a;
    border-bottom: 1px solid rgba(255, 255, 255, 0.06);
    padding: 10px 0;
}

.brix-logo img {
    filter: brightness(0) invert(1);
}

.brix-cat-btn {
    background: rgba(255, 255, 255, 0.08);
    color: #e2e8f0;
    border: 1px solid rgba(255, 255, 255, 0.1);
    font-size: 14px;
    font-weight: 500;
    padding: 7px 14px;
    border-radius: 8px;
    transition: all 0.15s;
    white-space: nowrap;
}

.brix-cat-btn:hover,
.brix-cat-btn:focus {
    background: rgba(255, 255, 255, 0.15);
    color: white;
    border-color: rgba(255, 255, 255, 0.2);
}

.brix-search-input {
    background: rgba(255, 255, 255, 0.08);
    border: 1px solid rgba(255, 255, 255, 0.1);
    color: #e2e8f0;
    font-size: 14px;
    padding: 8px 14px;
    border-radius: 8px 0 0 8px !important;
    transition: all 0.15s;
}

.brix-search-input::placeholder {
    color: #64748b;
    font-size: 13px;
}

.brix-search-input:focus {
    background: rgba(255, 255, 255, 0.12);
    border-color: #3b82f6;
    color: white;
    box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.2);
}

.brix-icon-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 38px;
    height: 38px;
    border-radius: 8px;
    background: rgba(255, 255, 255, 0.07);
    border: 1px solid rgba(255, 255, 255, 0.08);
    color: #cbd5e1;
    text-decoration: none;
    transition: all 0.15s;
    cursor: pointer;
}

.brix-icon-btn:hover {
    background: rgba(255, 255, 255, 0.15);
    color: white;
    border-color: rgba(255, 255, 255, 0.2);
}

.brix-user-btn {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 4px 10px 4px 4px;
    border-radius: 24px;
    background: rgba(255, 255, 255, 0.07);
    border: 1px solid rgba(255, 255, 255, 0.1);
    color: #e2e8f0;
    text-decoration: none;
    transition: all 0.15s;
    cursor: pointer;
}

.brix-user-btn:hover {
    background: rgba(255, 255, 255, 0.14);
    color: white;
}

.brix-user-btn::after {
    display: none;
}

.brix-user-btn[aria-expanded="true"]::after {
    display: none;
}

.dropdown-toggle::after {
    margin-left: 4px;
}

.brix-avatar {
    width: 28px;
    height: 28px;
    border-radius: 50%;
    object-fit: cover;
    flex-shrink: 0;
}

.brix-avatar-text {
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #3b82f6, #8b5cf6);
    color: white;
    font-size: 12px;
    font-weight: 700;
}

.brix-username {
    font-size: 13px;
    font-weight: 500;
    max-width: 120px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

/* Mega menu */
.mega-menu {
    background: #1e293b;
    border: 1px solid #334155;
    border-radius: 12px;
    padding: 16px !important;
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.4);
    margin-top: 6px !important;
}

.mega-section-title {
    font-size: 11px;
    font-weight: 700;
    color: #64748b;
    text-transform: uppercase;
    letter-spacing: 0.05em;
    margin-bottom: 8px;
    padding: 0 8px;
}

.mega-item {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 7px 8px;
    border-radius: 8px;
    color: #cbd5e1;
    text-decoration: none;
    font-size: 13.5px;
    transition: all 0.12s;
    white-space: nowrap;
}

.mega-item:hover {
    background: rgba(59, 130, 246, 0.12);
    color: #60a5fa;
}

.mega-icon {
    font-size: 15px;
    width: 22px;
    text-align: center;
    flex-shrink: 0;
}

/* User dropdown */
.dropdown-menu {
    background: #1e293b;
    border: 1px solid #334155;
    border-radius: 10px;
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.35);
    padding: 6px;
    min-width: 180px;
}

.dropdown-item {
    color: #cbd5e1;
    border-radius: 6px;
    font-size: 13.5px;
    padding: 8px 12px;
    transition: all 0.12s;
    display: flex;
    align-items: center;
}

.dropdown-item:hover {
    background: rgba(255, 255, 255, 0.08);
    color: white;
}

.dropdown-item.text-danger:hover {
    background: rgba(239, 68, 68, 0.12);
    color: #f87171;
}

.dropdown-header {
    font-size: 12px;
    color: #64748b !important;
}

.dropdown-divider {
    border-color: #334155;
    margin: 4px 0;
}
</style>
