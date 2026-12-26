import api from './api'

const startupService = {
  getMyProfile: () =>
    api.get('/startup/profile/me'),

  createProfile: (profileData) =>
    api.post('/startup/profile', profileData),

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

  getProposalHistory: (proposalId) =>
    api.get(`/startup/proposals/${proposalId}/history`),
}

export default startupService