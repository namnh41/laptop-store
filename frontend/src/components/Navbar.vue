<!-- src/components/Navbar.vue -->
<template>
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark sticky-top" style="z-index: 1030">
        <div class="container">
            <!-- Logo -->
            <RouterLink class="navbar-brand fw-bold" to="/">
                <img src="/logo.svg" alt="BRIX" style="height: 40px">
            </RouterLink>
            <!-- Toggle mobile -->
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navMenu">
                <span class="navbar-toggler-icon"></span>
            </button>

            <div class="collapse navbar-collapse" id="navMenu">
                <!-- Search -->
                <form class="d-flex mx-auto" style="width: 400px" @submit.prevent="search">
                    <input v-model="keyword" class="form-control me-2" type="search" placeholder="Tìm kiếm laptop...">
                    <button class="btn btn-outline-light" type="submit">Tìm</button>
                </form>

                <!-- Nav links -->
                <ul class="navbar-nav ms-auto align-items-center gap-2">
                    <li class="nav-item">
                        <RouterLink class="nav-link" to="/laptops">Sản phẩm</RouterLink>
                    </li>

                    <!-- Giỏ hàng -->
                    <li class="nav-item">
                        <RouterLink class="nav-link position-relative" to="/cart">
                            🛒
                            <span v-if="cartStore.totalItems > 0"
                                class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
                                {{ cartStore.totalItems }}
                            </span>
                        </RouterLink>
                    </li>

                    <!-- Chưa đăng nhập -->
                    <template v-if="!authStore.isLoggedIn">
                        <li class="nav-item">
                            <RouterLink class="btn btn-outline-light btn-sm" to="/login">
                                Đăng nhập
                            </RouterLink>
                        </li>
                        <li class="nav-item">
                            <RouterLink class="btn btn-primary btn-sm" to="/register">
                                Đăng ký
                            </RouterLink>
                        </li>
                    </template>

                    <!-- Đã đăng nhập -->
                    <template v-else>
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle" href="#" data-bs-toggle="dropdown">
                                👤 {{ authStore.user?.fullName }}
                            </a>
                            <ul class="dropdown-menu dropdown-menu-end">
                                <li>
                                    <RouterLink class="dropdown-item" to="/orders">
                                        Đơn hàng của tôi
                                    </RouterLink>
                                </li>
                                <li v-if="authStore.isAdminOrStaff">
                                    <RouterLink class="dropdown-item" to="/admin">
                                        Quản trị
                                    </RouterLink>
                                </li>
                                <li>
                                    <hr class="dropdown-divider">
                                </li>
                                <li>
                                    <button class="dropdown-item text-danger" @click="handleLogout">
                                        Đăng xuất
                                    </button>
                                </li>
                            </ul>
                        </li>
                    </template>
                </ul>
            </div>
        </div>
    </nav>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/authStore'
import { useCartStore } from '../stores/cartStore'

const router = useRouter()
const authStore = useAuthStore()
const cartStore = useCartStore()
const keyword = ref('')

function search() {
    if (keyword.value.trim()) {
        router.push({ name: 'LaptopList', query: { keyword: keyword.value } })
        keyword.value = ''
    }
}

async function handleLogout() {
    await authStore.logout()
    router.push({ name: 'Home' })
}
</script>