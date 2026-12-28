import { useCallback, useEffect, useState } from 'react'
import { Bell, CheckCheck, Trash2, RefreshCw } from 'lucide-react'
import notificationService from '../../services/notificationService'
import SuccessMessage from '../../components/common/SuccessMessage'

function NotificationsPage() {
  const [notifications, setNotifications] = useState([])
  const [loading, setLoading] = useState(true)
  const [refreshing, setRefreshing] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [busy, setBusy] = useState(false)

  const notifyCountChanged = () => {
    window.dispatchEvent(new Event('notifications-updated'))
  }

  const loadNotifications = useCallback(async (manualRefresh = false) => {
    try {
      setError('')
      if (manualRefresh) setRefreshing(true)

      const data = await notificationService.getNotifications()
      setNotifications(Array.isArray(data) ? data : [])
      notifyCountChanged()
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load notifications.')
    } finally {
      setLoading(false)
      setRefreshing(false)
    }
  }, [])

  useEffect(() => {
    loadNotifications()
  }, [loadNotifications])

  const handleMarkRead = async (id) => {
    try {
      setBusy(true)
      setError('')
      setSuccess('')
      await notificationService.markAsRead(id)
      setSuccess('Notification marked as read.')
      await loadNotifications()
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to update notification.')
    } finally {
      setBusy(false)
    }
  }

  const handleMarkAllRead = async () => {
    try {
      setBusy(true)
      setError('')
      setSuccess('')
      await notificationService.markAllAsRead()
      setSuccess('All notifications marked as read.')
      await loadNotifications()
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to mark notifications as read.')
    } finally {
      setBusy(false)
    }
  }

  const handleDelete = async (id) => {
    try {
      setBusy(true)
      setError('')
      setSuccess('')
      await notificationService.deleteNotification(id)
      setSuccess('Notification deleted.')
      setNotifications((current) => current.filter((item) => item.id !== id))
      notifyCountChanged()
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to delete notification.')
    } finally {
      setBusy(false)
    }
  }

  const unreadCount = notifications.filter((item) => !item.read).length

  return (
    <div className="mx-auto max-w-5xl space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Notifications</h1>
          <p className="mt-1 text-sm text-gray-500">
            Stay updated on proposals, invitations, and pilot activities.
          </p>
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => loadNotifications(true)}
            disabled={loading || refreshing || busy}
            className="inline-flex items-center gap-2 rounded-lg border border-gray-300 px-3 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50 disabled:opacity-50"
          >
            <RefreshCw size={16} className={refreshing ? 'animate-spin' : ''} />
            {refreshing ? 'Refreshing...' : 'Refresh'}
          </button>

          <button
            type="button"
            onClick={handleMarkAllRead}
            disabled={unreadCount === 0 || busy}
            className="inline-flex items-center gap-2 rounded-lg bg-blue-700 px-3 py-2 text-sm font-medium text-white hover:bg-blue-800 disabled:cursor-not-allowed disabled:opacity-50"
          >
            <CheckCheck size={16} />
            Mark all read
          </button>
        </div>
      </div>

      <div className="rounded-xl border border-gray-200 bg-white p-4">
        <p className="text-sm text-gray-600">
          <span className="font-semibold text-gray-900">{notifications.length}</span>
          {' '}total notifications
          <span className="mx-2 text-gray-300">|</span>
          <span className="font-semibold text-blue-700">{unreadCount}</span>
          {' '}unread
        </p>
      </div>

      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
          {error}
        </div>
      )}

      <SuccessMessage message={success} onClose={() => setSuccess('')} />

      {loading ? (
        <div className="rounded-xl border border-gray-200 bg-white p-10 text-center text-sm text-gray-500">
          Loading notifications...
        </div>
      ) : notifications.length === 0 ? (
        <div className="rounded-xl border border-gray-200 bg-white px-6 py-14 text-center">
          <Bell className="mx-auto text-gray-300" size={38} />
          <h2 className="mt-3 font-semibold text-gray-900">No notifications yet</h2>
          <p className="mt-1 text-sm text-gray-500">
            Important platform updates will appear here.
          </p>
        </div>
      ) : (
        <div className="overflow-hidden rounded-xl border border-gray-200 bg-white">
          {notifications.map((item) => (
            <div
              key={item.id}
              className={`flex flex-col gap-4 border-b border-gray-100 p-5 last:border-b-0 sm:flex-row sm:items-start sm:justify-between ${
                item.read ? 'bg-white' : 'bg-blue-50/60'
              }`}
            >
              <div className="flex min-w-0 gap-3">
                <div className={`mt-1 rounded-full p-2 ${
                  item.read ? 'bg-gray-100 text-gray-500' : 'bg-blue-100 text-blue-700'
                }`}>
                  <Bell size={18} />
                </div>

                <div className="min-w-0">
                  <div className="flex flex-wrap items-center gap-2">
                    <h3 className="font-semibold text-gray-900">{item.title}</h3>
                    {!item.read && (
                      <span className="rounded-full bg-blue-100 px-2 py-0.5 text-xs font-medium text-blue-700">
                        Unread
                      </span>
                    )}
                  </div>
                  <p className="mt-1 whitespace-pre-wrap text-sm leading-6 text-gray-600">
                    {item.message}
                  </p>
                  <p className="mt-2 text-xs text-gray-400">
                    {item.createdAt
                      ? new Date(item.createdAt).toLocaleString()
                      : ''}
                  </p>
                </div>
              </div>

              <div className="flex shrink-0 items-center gap-2 sm:justify-end">
                {!item.read && (
                  <button
                    type="button"
                    onClick={() => handleMarkRead(item.id)}
                    disabled={busy}
                    className="rounded-lg border border-blue-200 px-3 py-2 text-xs font-medium text-blue-700 hover:bg-blue-50 disabled:opacity-50"
                  >
                    Mark read
                  </button>
                )}
                <button
                  type="button"
                  onClick={() => handleDelete(item.id)}
                  disabled={busy}
                  aria-label="Delete notification"
                  className="rounded-lg border border-gray-200 p-2 text-gray-500 hover:bg-red-50 hover:text-red-600 disabled:opacity-50"
                >
                  <Trash2 size={16} />
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}

export default NotificationsPage