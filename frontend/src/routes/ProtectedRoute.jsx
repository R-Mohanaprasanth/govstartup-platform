import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../context/useAuth'

const roleDashboard = {
  GOVERNMENT: '/government/dashboard',
  STARTUP: '/startup/dashboard',
  ADMIN: '/admin/dashboard',
}

function ProtectedRoute({ allowedRoles }) {
  const { isAuthenticated, role, loading } = useAuth()
  const location = useLocation()

  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center">
        <p className="text-gray-600">Checking authentication...</p>
      </div>
    )
  }

  if (!isAuthenticated) {
    return (
      <Navigate
        to="/login"
        state={{ from: location }}
        replace
      />
    )
  }

  if (!allowedRoles.includes(role)) {
    const dashboard = roleDashboard[role]

    return (
      <Navigate
        to={dashboard || '/login'}
        replace
      />
    )
  }

  return <Outlet />
}

export default ProtectedRoute
