import api from './api'

const startupService = {
  getMyProfile: () =>
    api.get('/startup/profile/me'),

  createProfile: (profileData) =>
    api.post('/startup/profile', profileData),

  updateProfile: (profileData) =>
    api.put('/startup/profile', profileData),

  getProducts: () =>
    api.get('/startup/products'),

  addProduct: (productData) =>
    api.post('/startup/products', productData),

  getTechnologies: () =>
    api.get('/startup/technologies'),

  addTechnology: (technologyData) =>
    api.post('/startup/technologies', technologyData),

  getDocuments: () =>
    api.get('/startup/documents'),

  uploadDocument: (formData) =>
    api.post('/startup/documents', formData),

  getOpportunities: () =>
    api.get('/startup/opportunities'),

  getInvitations: () =>
    api.get('/startup/invitations'),

  respondToInvitation: (invitationId, status) =>
    api.patch(`/startup/invitations/${invitationId}/response`, { status }),

  submitProposal: (proposalData) =>
    api.post('/startup/proposals', proposalData),

  getProposals: () =>
    api.get('/startup/proposals'),

  getProposal: (proposalId) =>
    api.get(`/startup/proposals/${proposalId}`),

  getPilots: () =>
    api.get('/startup/pilots'),

  getPilot: (pilotId) =>
    api.get(`/startup/pilots/${pilotId}`),

  getPilotHistory: (pilotId) =>
    api.get(`/startup/pilots/${pilotId}/history`),
  getPilotMilestones: (pilotId) =>
    api.get(`/startup/pilots/${pilotId}/milestones`),

  updatePilotMilestoneProgress: (pilotId, milestoneId, progressData) =>
    api.patch(`/startup/pilots/${pilotId}/milestones/${milestoneId}/progress`, progressData),

  getPilotMilestoneHistory: (pilotId, milestoneId) =>
    api.get(`/startup/pilots/${pilotId}/milestones/${milestoneId}/history`),
  getPilotKpis: (pilotId) =>
    api.get(`/startup/pilots/${pilotId}/kpis`),

  submitPilotKpiMeasurement: (pilotId, kpiId, measurementData) =>
    api.post(`/startup/pilots/${pilotId}/kpis/${kpiId}/measurements`, measurementData),

  getPilotKpiMeasurements: (pilotId, kpiId) =>
    api.get(`/startup/pilots/${pilotId}/kpis/${kpiId}/measurements`),

  getPilotKpiMeasurementHistory: (pilotId, kpiId, measurementId) =>
    api.get(`/startup/pilots/${pilotId}/kpis/${kpiId}/measurements/${measurementId}/history`),
  getProposalHistory: (proposalId) =>
    api.get(`/startup/proposals/${proposalId}/history`),
}

export default startupService