import api from './api'

const notificationService = {
  getNotifications: async () => {
    const response = await api.get('/notifications')
    return response.data
  },
  getUnreadCount: async () => {
    const response = await api.get('/notifications/unread-count')
    return response.data
  },
  markAsRead: async (notificationId) => {
    const response = await api.patch(`/notifications/${notificationId}/read`)
    return response.data
  },
  markAllAsRead: async () => {
    const response = await api.patch('/notifications/read-all')
    return response.data
  },
  deleteNotification: async (notificationId) => {
    await api.delete(`/notifications/${notificationId}`)
  },
}

export default notificationService