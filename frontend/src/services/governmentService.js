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

  analyzeProblem: (problemId) =>
    api.post(`/government/problems/${problemId}/analyze`),

  evaluateMatches: (problemId) =>
    api.post(`/government/problems/${problemId}/phase-d/matches/evaluate`),

  getPhaseDMatches: (problemId) =>
    api.get(`/government/problems/${problemId}/phase-d/matches`),

  inviteStartup: (problemId, matchingResultId, message) =>
    api.post(
      `/government/problems/${problemId}/invitations/${matchingResultId}`,
      { message }
    ),

  getProposals: () =>
    api.get('/government/proposals'),

  reviewProposal: (proposalId, reviewData) =>
    api.patch(`/government/proposals/${proposalId}/review`, reviewData),

  getProposalHistory: (proposalId) =>
    api.get(`/government/proposals/${proposalId}/history`),
  getInvitations: (problemId) =>
    api.get(`/government/problems/${problemId}/invitations`),
}

export default governmentService