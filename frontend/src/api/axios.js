// src/api/axios.js
import axios from 'axios'

const instance = axios.create({
    baseURL: 'http://localhost:8080',
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json'
    }
})

// Request interceptor - tự động thêm token vào header
instance.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('accessToken')
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }

        // Thêm session id cho guest
        const sessionId = localStorage.getItem('sessionId') || generateSessionId()
        config.headers['X-Session-Id'] = sessionId

        return config
    },
    (error) => Promise.reject(error)
)

// Response interceptor - tự động refresh token khi hết hạn
instance.interceptors.response.use(
    (response) => response,
    async (error) => {
        const originalRequest = error.config

        // Token hết hạn (401) → thử refresh
        if (error.response?.status === 401 && !originalRequest._retry) {
            originalRequest._retry = true

            try {
                const refreshToken = localStorage.getItem('refreshToken')
                if (!refreshToken) throw new Error('No refresh token')

                const res = await axios.post('http://localhost:8080/auth/refresh', {
                    refreshToken
                })

                const newAccessToken = res.data.data.accessToken
                localStorage.setItem('accessToken', newAccessToken)
                originalRequest.headers.Authorization = `Bearer ${newAccessToken}`

                return instance(originalRequest)
            } catch (err) {
                // Refresh thất bại → logout
                localStorage.removeItem('accessToken')
                localStorage.removeItem('refreshToken')
                localStorage.removeItem('user')
                window.location.href = '/login'
            }
        }

        return Promise.reject(error)
    }
)

// Tạo session id cho guest
function generateSessionId() {
    const id = 'guest-' + Math.random().toString(36).substring(2)
    localStorage.setItem('sessionId', id)
    return id
}

export default instance