import axios from 'axios';

const API_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Intercepteur pour ajouter le token
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Intercepteur pour gérer les erreurs
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      const message = error.response?.data?.message || 'Session invalide, veuillez s\'authentifier';
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      // Afficher le message avant la redirection
      alert(message);
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default api;

