import api from './api'

const adminService = {
  // Dashboard statistics
  getDashboardStats: () =>
    api.get('/admin/dashboard'),

  // User management
  getAllUsers: () =>
    api.get('/admin/users'),

  updateUserStatus: (userId, enabled) =>
    api.patch(`/admin/users/${userId}/status`, { enabled }),

  // Verification management
  getAllVerifications: () =>
    api.get('/admin/verifications'),

  updateVerification: (type, id, status, remarks) =>
    api.patch(`/admin/verifications/${type}/${id}`, {
      status,
      remarks,
    }),
}

export default adminService
