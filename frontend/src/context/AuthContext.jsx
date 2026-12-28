import { useEffect, useState } from 'react'
import { AuthContext } from './authContextDefinition'
import api from '../services/api'

function getStoredUser() {
  const token = localStorage.getItem('authToken')
  const storedUser = localStorage.getItem('authUser')

  if (!token || !storedUser) return null

  try {
    return JSON.parse(storedUser)
  } catch {
    localStorage.removeItem('authToken')
    localStorage.removeItem('authUser')
    return null
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(getStoredUser)
  const [token, setToken] = useState(() => localStorage.getItem('authToken'))

  useEffect(() => {
    const handleSessionExpired = () => {
      localStorage.removeItem('authToken')
      localStorage.removeItem('authUser')
      setToken(null)
      setUser(null)
    }

    const handleTokenRefreshed = (event) => {
      if (event.detail) {
        setToken(event.detail)
      }
    }

    window.addEventListener('auth:session-expired', handleSessionExpired)
    window.addEventListener('auth:token-refreshed', handleTokenRefreshed)

    return () => {
      window.removeEventListener('auth:session-expired', handleSessionExpired)
      window.removeEventListener('auth:token-refreshed', handleTokenRefreshed)
    }
  }, [])

  const login = async (credentials) => {
    const response = await api.post('/auth/login', credentials)
    const data = response.data

    if (!data.token || !data.role) {
      throw new Error('Invalid login response from server')
    }

    const authUser = {
      userId: data.userId,
      fullName: data.fullName,
      email: data.email,
      role: data.role,
    }

    localStorage.setItem('authToken', data.token)
    localStorage.setItem('authUser', JSON.stringify(authUser))

    setToken(data.token)
    setUser(authUser)

    return authUser
  }

  const logout = async () => {
    try {
      await api.post(
        '/auth/logout',
        {},
        {
          headers: {
            'X-Refresh-Request': 'true',
          },
        }
      )
    } catch {
      // Always clear local authentication, even if the server is unavailable.
    } finally {
      localStorage.removeItem('authToken')
      localStorage.removeItem('authUser')
      setToken(null)
      setUser(null)
    }
  }

  const value = {
    user,
    token,
    loading: false,
    login,
    logout,
    isAuthenticated: Boolean(token && user),
    role: user?.role,
  }

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  )
}