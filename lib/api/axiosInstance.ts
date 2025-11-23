import axios from 'axios'

const axiosInstance = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 30000, // 30 segundos timeout
  // Optimizaciones de rendimiento
  maxRedirects: 5,
  validateStatus: (status) => status < 500, // No lanzar error para 4xx
})

// Interceptor para agregar token JWT
axiosInstance.interceptors.request.use(
  (config) => {
    if (typeof window !== 'undefined' && config && config.headers) {
      const token = sessionStorage.getItem('accessToken')
      if (token) {
        config.headers.Authorization = `Bearer ${token}`
      }
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Interceptor para manejar errores de autenticación y red
axiosInstance.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config

    // Mejorar mensajes de error de red
    if (!error.response) {
      // Error de red (backend no disponible, CORS, timeout, etc.)
      if (error.message === 'Network Error' || error.code === 'ERR_NETWORK') {
        const baseURL = axiosInstance.defaults.baseURL || 'http://localhost:8080/api'
        error.userMessage = `No se pudo conectar con el servidor.\n\nPor favor verifica que:\n1. El backend esté corriendo en ${baseURL}\n2. Tu conexión a internet esté funcionando\n3. No haya problemas de firewall`
      } else if (error.code === 'ECONNABORTED' || error.message.includes('timeout')) {
        error.userMessage = 'La solicitud tardó demasiado tiempo. El servidor podría estar sobrecargado.'
      }
      return Promise.reject(error)
    }

    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true

      try {
        // Intentar refrescar el token
        if (typeof window !== 'undefined') {
          const refreshToken = sessionStorage.getItem('refreshToken')
          if (refreshToken) {
            const response = await axios.post(`${process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api'}/auth/refresh`, {
              refreshToken,
            })

            const { accessToken } = response.data.data
            sessionStorage.setItem('accessToken', accessToken)

            originalRequest.headers.Authorization = `Bearer ${accessToken}`
            return axiosInstance(originalRequest)
          }
        }
      } catch (refreshError: any) {
        // Si falla el refresh, limpiar tokens y redirigir a login
        if (typeof window !== 'undefined') {
          sessionStorage.clear()
          // Solo redirigir si no estamos ya en la página de login
          if (window.location.pathname !== '/login') {
            window.location.href = '/login'
          }
        }
        return Promise.reject(refreshError)
      }
    }

    return Promise.reject(error)
  }
)

export default axiosInstance

