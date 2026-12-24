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
}

export default startupService