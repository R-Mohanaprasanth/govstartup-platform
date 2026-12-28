import { useCallback, useEffect, useState } from 'react'
import { Outlet, useLocation, useNavigate } from 'react-router-dom'
import { Menu, X, Bell } from 'lucide-react'
import Navbar from '../components/layout/Navbar'
import Sidebar from '../components/layout/Sidebar'
import { useAuth } from '../context/useAuth'
import notificationService from '../services/notificationService'

function DashboardLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(false)
  const [unreadCount, setUnreadCount] = useState(0)
  const { role } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const notificationPath = {
    GOVERNMENT: '/government/notifications',
    STARTUP: '/startup/notifications',
    ADMIN: '/admin/notifications',
  }[role]

  const loadUnreadCount = useCallback(async () => {
    try {
      const data = await notificationService.getUnreadCount()
      setUnreadCount(Number(data?.unreadCount) || 0)
    } catch {
      // Keep the dashboard usable if notification loading fails.
    }
  }, [])

  useEffect(() => {
    loadUnreadCount()

    const handleNotificationsUpdated = () => {
      loadUnreadCount()
    }

    window.addEventListener('notifications-updated', handleNotificationsUpdated)

    const intervalId = setInterval(loadUnreadCount, 30000)

    return () => {
      window.removeEventListener('notifications-updated', handleNotificationsUpdated)
      clearInterval(intervalId)
    }
  }, [loadUnreadCount])

  return (
    <div className="flex min-h-screen flex-col bg-gray-50">
      <Navbar />

      <div className="flex flex-1">
        <div className="hidden md:block">
          <Sidebar />
        </div>

        {sidebarOpen && (
          <div className="fixed inset-0 z-40 md:hidden">
            <button
              type="button"
              className="absolute inset-0 bg-black/40"
              onClick={() => setSidebarOpen(false)}
              aria-label="Close navigation"
            />

            <div className="absolute inset-y-0 left-0 z-10">
              <div className="flex h-full">
                <Sidebar />
                <button
                  type="button"
                  onClick={() => setSidebarOpen(false)}
                  className="m-3 h-9 rounded-lg bg-white p-2 text-gray-700 shadow"
                  aria-label="Close sidebar"
                >
                  <X size={20} />
                </button>
              </div>
            </div>
          </div>
        )}

        <main className="min-w-0 flex-1 p-5 md:p-8">
          <div className="mb-5 flex items-center justify-between">
            <button
              type="button"
              onClick={() => setSidebarOpen(true)}
              className="inline-flex items-center gap-2 rounded-lg border border-gray-200 bg-white px-3 py-2 text-sm font-medium text-gray-700 md:hidden"
              aria-label="Open navigation menu"
            >
              <Menu size={18} />
              Menu
            </button>

            <div className="ml-auto">
              {notificationPath && (
                <button
                  type="button"
                  onClick={() => navigate(notificationPath)}
                  className="relative inline-flex items-center justify-center rounded-lg border border-gray-200 bg-white p-2.5 text-gray-600 shadow-sm hover:bg-gray-50 hover:text-blue-700"
                  aria-label={`Notifications, ${unreadCount} unread`}
                  title="Notifications"
                >
                  <Bell size={21} />
                  {unreadCount > 0 && (
                    <span className="absolute -right-1 -top-1 flex h-5 min-w-5 items-center justify-center rounded-full bg-red-600 px-1 text-xs font-bold text-white">
                      {unreadCount > 99 ? '99+' : unreadCount}
                    </span>
                  )}
                </button>
              )}
            </div>
          </div>

          <Outlet />
        </main>
      </div>
    </div>
  )
}

export default DashboardLayout