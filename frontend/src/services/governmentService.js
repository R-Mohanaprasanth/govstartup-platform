import api from './api'

const governmentService = {
  getMyDepartment: () =>
    api.get('/government/department/me'),

  createDepartment: (departmentData) =>
    api.post('/government/department', departmentData),

  getMyProblems: () =>
    api.get('/government/problems/mine'),

  createProblem: (problemData) =>
    api.post('/government/problems', problemData),

  getDocuments: () =>
    api.get('/government/documents'),

  uploadDocument: (formData) =>
    api.post('/government/documents', formData),
}

export default governmentService