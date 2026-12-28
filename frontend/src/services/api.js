import axios from 'axios'

const baseURL = import.meta.env.VITE_API_BASE_URL

const api = axios.create({
  baseURL,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
})

let refreshPromise = null

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('authToken')

    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }

    if (
      typeof FormData !== 'undefined' &&
      config.data instanceof FormData
    ) {
      if (typeof config.headers.delete === 'function') {
        config.headers.delete('Content-Type')
      } else {
        delete config.headers['Content-Type']
      }
    }

    return config
  },
  (error) => Promise.reject(error)
)

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config
    const status = error.response?.status
    const requestUrl = originalRequest?.url || ''

    const isAuthRequest =
      requestUrl.includes('/auth/login') ||
      requestUrl.includes('/auth/register') ||
      requestUrl.includes('/auth/refresh') ||
      requestUrl.includes('/auth/logout')

    if (
      status !== 401 ||
      !originalRequest ||
      originalRequest._retry ||
      isAuthRequest
    ) {
      return Promise.reject(error)
    }

    originalRequest._retry = true

    try {
      if (!refreshPromise) {
        refreshPromise = axios.post(
          `${baseURL}/auth/refresh`,
          {},
          {
            withCredentials: true,
            headers: {
              'Content-Type': 'application/json',
              'X-Refresh-Request': 'true',
            },
          }
        ).finally(() => {
          refreshPromise = null
        })
      }

      const refreshResponse = await refreshPromise
      const newToken = refreshResponse.data?.token

      if (!newToken) {
        throw new Error('Refresh response did not contain an access token.')
      }

      localStorage.setItem('authToken', newToken)
      window.dispatchEvent(new CustomEvent('auth:token-refreshed', { detail: newToken }))

      originalRequest.headers = originalRequest.headers || {}
      originalRequest.headers.Authorization = `Bearer ${newToken}`

      return api(originalRequest)
    } catch (refreshError) {
      const refreshStatus = refreshError.response?.status

      if (refreshStatus === 401 || refreshStatus === 403) {
        localStorage.removeItem('authToken')
        localStorage.removeItem('authUser')
        window.dispatchEvent(new Event('auth:session-expired'))
      }

      return Promise.reject(error)
    }
  }
)

export default api