// src/stores/authStore.js
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '../api/authApi'
import { cartApi } from '../api/productApi'

export const useAuthStore = defineStore('auth', () => {

    const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
    const token = ref(localStorage.getItem('accessToken') || null)

    const isLoggedIn = computed(() => !!token.value)
    const isAdmin = computed(() => user.value?.role === 'ADMIN')
    const isStaff = computed(() => user.value?.role === 'STAFF')
    const isAdminOrStaff = computed(() => isAdmin.value || isStaff.value)

    // Đăng ký
    async function register(email, password, fullName) {
        const res = await authApi.register({ email, password, fullName })
        setAuth(res.data.data)
        return res.data
    }

    // Đăng nhập
    async function login(email, password) {
        const res = await authApi.login({ email, password })
        setAuth(res.data.data)

        // Merge giỏ hàng guest vào user sau khi đăng nhập
        await cartApi.mergeCart().catch(() => { })

        return res.data
    }

    // Đăng nhập Google
    async function loginWithGoogle(googleId, email, fullName, avatarUrl) {
        const res = await authApi.googleLogin({ googleId, email, fullName, avatarUrl })
        setAuth(res.data.data)
        await cartApi.mergeCart().catch(() => { })
        return res.data
    }

    // Đăng xuất
    async function logout() {
        const refreshToken = localStorage.getItem('refreshToken')
        if (refreshToken) {
            await authApi.logout(refreshToken).catch(() => { })
        }
        clearAuth()
    }

    function setAuth(data) {
        token.value = data.accessToken
        user.value = data.user
        localStorage.setItem('accessToken', data.accessToken)
        localStorage.setItem('refreshToken', data.refreshToken)
        localStorage.setItem('user', JSON.stringify(data.user))
    }

    function clearAuth() {
        token.value = null
        user.value = null
        localStorage.removeItem('accessToken')
        localStorage.removeItem('refreshToken')
        localStorage.removeItem('user')
    }

    return { user, token, isLoggedIn, isAdmin, isStaff, isAdminOrStaff, register, login, loginWithGoogle, logout }
})