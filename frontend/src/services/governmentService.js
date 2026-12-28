import api from './api'

const governmentService = {
  getMyDepartment: () =>
    api.get('/government/department/me'),

  createDepartment: (departmentData) =>
    api.post('/government/department', departmentData),

  updateDepartment: (departmentData) =>
    api.put('/government/department', departmentData),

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

  analyzeProposal: (proposalId) =>
    api.post(`/government/proposals/${proposalId}/ai-analysis`),

  getProposalAiAnalysisHistory: (proposalId) =>
    api.get(`/government/proposals/${proposalId}/ai-analysis`),

  createPilot: (proposalId, pilotData) =>
    api.post(`/government/pilots/from-proposal/${proposalId}`, pilotData),

  getPilots: () =>
    api.get('/government/pilots'),

  getPilot: (pilotId) =>
    api.get(`/government/pilots/${pilotId}`),

  updatePilotStatus: (pilotId, statusData) =>
    api.patch(`/government/pilots/${pilotId}/status`, statusData),

  getPilotHistory: (pilotId) =>
    api.get(`/government/pilots/${pilotId}/history`),
  getPilotMilestones: (pilotId) =>
    api.get(`/government/pilots/${pilotId}/milestones`),

  createPilotMilestone: (pilotId, milestoneData) =>
    api.post(`/government/pilots/${pilotId}/milestones`, milestoneData),

  reviewPilotMilestone: (pilotId, milestoneId, reviewData) =>
    api.patch(`/government/pilots/${pilotId}/milestones/${milestoneId}/review`, reviewData),

  getPilotMilestoneHistory: (pilotId, milestoneId) =>
    api.get(`/government/pilots/${pilotId}/milestones/${milestoneId}/history`),
  getPilotKpis: (pilotId) =>
    api.get(`/government/pilots/${pilotId}/kpis`),

  createPilotKpi: (pilotId, kpiData) =>
    api.post(`/government/pilots/${pilotId}/kpis`, kpiData),

  getPilotKpiMeasurements: (pilotId, kpiId) =>
    api.get(`/government/pilots/${pilotId}/kpis/${kpiId}/measurements`),

  reviewPilotKpiMeasurement: (pilotId, kpiId, measurementId, reviewData) =>
    api.patch(`/government/pilots/${pilotId}/kpis/${kpiId}/measurements/${measurementId}/review`, reviewData),

  getPilotKpiMeasurementHistory: (pilotId, kpiId, measurementId) =>
    api.get(`/government/pilots/${pilotId}/kpis/${kpiId}/measurements/${measurementId}/history`),
  getInvitations: (problemId) =>
    api.get(`/government/problems/${problemId}/invitations`),
}

export default governmentService