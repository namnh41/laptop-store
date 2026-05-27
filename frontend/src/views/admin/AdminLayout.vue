<!-- src/views/admin/AdminLayout.vue -->
<template>
    <div class="d-flex" style="min-height: 100vh">

        <!-- Sidebar -->
        <div class="bg-dark text-white flex-shrink-0 d-flex flex-column"
            style="width: 240px; min-height: 100vh; position: fixed; top: 0; left: 0; z-index: 999">

            <!-- Logo -->
            <div class="p-3 border-bottom border-secondary">
                <h5 class="fw-bold mb-0 text-white">🖥️ Admin Panel</h5>
                <small class="text-muted">{{ authStore.user?.fullName }}</small>
            </div>

            <!-- Menu -->
            <nav class="flex-grow-1 py-2 overflow-auto">
                <ul class="nav flex-column gap-1 px-2">
                    <li v-for="item in visibleMenuItems" :key="item.name">
                        <!-- Group label -->
                        <div v-if="item.type === 'label'" class="text-muted small px-2 pt-3 pb-1 text-uppercase"
                            style="font-size: 0.7rem; letter-spacing: 0.08em">
                            {{ item.label }}
                        </div>

                        <!-- Menu item -->
                        <RouterLink v-else :to="item.to"
                            class="nav-link d-flex align-items-center gap-2 px-3 py-2 rounded text-white"
                            :class="{ 'bg-primary': isActive(item.to) }" style="transition: background 0.15s">
                            <span>{{ item.icon }}</span>
                            <span>{{ item.label }}</span>
                        </RouterLink>
                    </li>
                </ul>
            </nav>

            <!-- Footer -->
            <div class="p-3 border-top border-secondary d-flex flex-column gap-2">
                <RouterLink to="/pos" class="btn btn-warning btn-sm fw-bold">
                    🏪 Bán hàng
                </RouterLink>
                <RouterLink to="/" class="btn btn-outline-light btn-sm">
                    ← Về trang chủ
                </RouterLink>
            </div>
        </div>

        <!-- Main content -->
        <div class="flex-grow-1 bg-light" style="margin-left: 240px; min-height: 100vh">

            <!-- Topbar -->
            <div class="bg-white border-bottom px-4 py-3 d-flex justify-content-between align-items-center sticky-top"
                style="z-index: 100">
                <div>
                    <h5 class="fw-bold mb-0">{{ currentTitle }}</h5>
                    <small class="text-muted">{{ currentBreadcrumb }}</small>
                </div>
                <div class="d-flex align-items-center gap-3">
                    <span class="text-muted small">{{ today }}</span>
                    <span class="badge bg-primary">{{ authStore.user?.role }}</span>
                </div>
            </div>

            <!-- Page content -->
            <div class="p-4">
                <RouterView />
            </div>
        </div>
    </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '../../stores/authStore'

const route = useRoute()
const authStore = useAuthStore()

const allMenuItems = [
    { type: 'label', label: 'Tổng quan' },
    { icon: '📊', label: 'Dashboard', to: '/admin', name: 'AdminDashboard', adminOnly: true },

    { type: 'label', label: 'Quản lý' },
    { icon: '📦', label: 'Đơn hàng', to: '/admin/orders', name: 'AdminOrders' },
    { icon: '💻', label: 'Sản phẩm', to: '/admin/products', name: 'AdminProducts' },
    { icon: '🏷️', label: 'Thương hiệu & DM', to: '/admin/brands-categories', name: 'AdminBrandsCategories' },

    { type: 'label', label: 'Hệ thống' },
    { icon: '👤', label: 'Khách hàng', to: '/admin/customers', name: 'AdminCustomers' },
    { icon: '🎫', label: 'Mã giảm giá', to: '/admin/coupons', name: 'AdminCoupons', adminOnly: true },
    { icon: '🔄', label: 'Trả hàng', to: '/admin/returns', name: 'AdminReturns' },
    { icon: '👔', label: 'Nhân viên', to: '/admin/staff', name: 'AdminStaff', adminOnly: true },
]

const visibleMenuItems = computed(() => {
    if (authStore.isAdmin) return allMenuItems
    return allMenuItems.filter(item => !item.adminOnly)
})

const titleMap = {
    '/admin': { title: 'Dashboard', breadcrumb: 'Tổng quan hệ thống' },
    '/admin/orders': { title: 'Quản lý đơn hàng', breadcrumb: 'Xem và cập nhật trạng thái đơn hàng' },
    '/admin/products': { title: 'Quản lý sản phẩm' },
    '/admin/brands-categories': { title: 'Thương hiệu & Danh mục', breadcrumb: 'Quản lý thương hiệu và danh mục sản phẩm' },
    '/admin/customers': { title: 'Quản lý khách hàng', breadcrumb: 'Danh sách và thông tin khách hàng' },
    '/admin/users': { title: 'Quản lý người dùng', breadcrumb: 'Danh sách tài khoản hệ thống' },
    '/admin/coupons': { title: 'Mã giảm giá', breadcrumb: 'Tạo và quản lý coupon' },
    '/admin/returns': { title: 'Quản lý trả hàng', breadcrumb: 'Xử lý yêu cầu trả hàng từ khách' },
    '/admin/staff': { title: 'Quản lý nhân viên', breadcrumb: 'Danh sách ADMIN và STAFF' },
}

const currentTitle = computed(() => titleMap[route.path]?.title || 'Admin')
const currentBreadcrumb = computed(() => titleMap[route.path]?.breadcrumb || '')
const today = computed(() => new Date().toLocaleDateString('vi-VN', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' }))

function isActive(to) {
    if (to === '/admin') return route.path === '/admin'
    return route.path.startsWith(to)
}
</script>

<style scoped>
.nav-link:hover {
    background: rgba(255, 255, 255, 0.1) !important;
}
</style>