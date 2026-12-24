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

  // Organization verification
  getAllVerifications: () =>
    api.get('/admin/verifications'),

  updateVerification: (type, id, status, remarks) =>
    api.patch(`/admin/verifications/${type}/${id}`, {
      status,
      remarks,
    }),

  // Document verification
  getAllDocuments: (type, status) =>
    api.get('/admin/documents', {
      params: {
        ...(type && type !== 'ALL' ? { type } : {}),
        ...(status && status !== 'ALL' ? { status } : {}),
      },
    }),

  updateDocument: (type, id, status, remarks) =>
    api.patch(`/admin/documents/${type}/${id}`, {
      status,
      remarks,
    }),

  getDocumentFile: (type, id, download = false) =>
    api.get(`/admin/documents/${type}/${id}/file`, {
      params: download ? { download: true } : {},
      responseType: 'blob',
    }),
}

export default adminService