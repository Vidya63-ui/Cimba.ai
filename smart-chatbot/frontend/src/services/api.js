import axios from 'axios'

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api'

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

export const chatAPI = {
  // Send a query to the chatbot
  sendQuery: (userQuery, userId = 'anonymous') => {
    return apiClient.post('/chat/query', {
      userQuery,
      userId,
      conversationHistory: [],
    })
  },

  // Health check
  healthCheck: () => {
    return apiClient.get('/chat/health')
  },
}

export const faqAPI = {
  // Get all FAQs
  getAllFAQs: () => {
    return apiClient.get('/faqs')
  },

  // Get FAQ by ID
  getFAQById: (id) => {
    return apiClient.get(`/faqs/${id}`)
  },

  // Create a new FAQ
  createFAQ: (faq) => {
    return apiClient.post('/faqs', faq)
  },

  // Update a FAQ
  updateFAQ: (id, faq) => {
    return apiClient.put(`/faqs/${id}`, faq)
  },

  // Delete a FAQ
  deleteFAQ: (id) => {
    return apiClient.delete(`/faqs/${id}`)
  },

  // Search FAQs
  searchFAQs: (keyword) => {
    return apiClient.get('/faqs/search', {
      params: { keyword },
    })
  },

  // Get FAQs by category
  getFAQsByCategory: (category) => {
    return apiClient.get(`/faqs/category/${category}`)
  },

  // Initialize sample FAQs
  initializeSampleFAQs: () => {
    return apiClient.post('/faqs/init-samples')
  },
}

export default apiClient
