// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/authStore'

const routes = [
    // ==================== PUBLIC ====================
    { path: '/', name: 'Home', component: () => import('../views/HomeView.vue') },
    { path: '/laptops', name: 'LaptopList', component: () => import('../views/LaptopListView.vue') },
    { path: '/laptops/:slug', name: 'LaptopDetail', component: () => import('../views/LaptopDetailView.vue') },
    { path: '/cart', name: 'Cart', component: () => import('../views/CartView.vue') },
    { path: '/checkout', name: 'Checkout', component: () => import('../views/CheckoutView.vue') },
    { path: '/orders', name: 'Orders', component: () => import('../views/OrdersView.vue'), meta: { requiresAuth: true } },
    { path: '/login', name: 'Login', component: () => import('../views/LoginView.vue'), meta: { guestOnly: true } },
    { path: '/register', name: 'Register', component: () => import('../views/RegisterView.vue'), meta: { guestOnly: true } },
    { path: '/profile', name: 'Profile', component: () => import('../views/ProfileView.vue'), meta: { requiresAuth: true } },

    // ==================== ADMIN ====================
    {
        path: '/admin',
        component: () => import('../views/admin/AdminLayout.vue'),
        meta: { requiresAdmin: true },
        children: [
            { path: '', name: 'AdminDashboard', component: () => import('../views/admin/AdminDashboard.vue') },
            { path: 'orders', name: 'AdminOrders', component: () => import('../views/admin/AdminOrders.vue') },
            { path: 'products', name: 'AdminProducts', component: () => import('../views/admin/AdminProducts.vue') },
            { path: 'products/:id', name: 'AdminProductDetail', component: () => import('../views/admin/AdminProductDetail.vue') },
            { path: 'brands-categories', name: 'AdminBrandsCategories', component: () => import('../views/admin/AdminBrandsCategories.vue') },
            { path: 'users', name: 'AdminUsers', component: () => import('../views/admin/AdminUsers.vue') },
            { path: 'coupons', name: 'AdminCoupons', component: () => import('../views/admin/AdminCoupons.vue') },
            { path: 'serials', name: 'AdminSerials', component: () => import('../views/admin/AdminSerials.vue') },
        ]
    },

    // ==================== POS ====================
    { path: '/pos', name: 'POS', component: () => import('../views/pos/POSView.vue'), meta: { requiresAdmin: true } },
]

const router = createRouter({
    history: createWebHistory(),
    routes,
    scrollBehavior() { return { top: 0 } }
})

router.beforeEach((to, from, next) => {
    const authStore = useAuthStore()
    if (to.meta.requiresAuth && !authStore.isLoggedIn) {
        next({ name: 'Login', query: { redirect: to.fullPath } })
    } else if (to.meta.requiresAdmin && !authStore.isAdminOrStaff) {
        next({ name: 'Home' })
    } else if (to.meta.guestOnly && authStore.isLoggedIn) {
        next({ name: 'Home' })
    } else {
        next()
    }
})

export default router