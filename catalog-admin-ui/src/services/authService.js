import api from './api';

const authService = {
  login: (username, password) =>
    api.post('/auth/login', { username, password }),

  getCurrentUser: () => {
    const raw = localStorage.getItem('user');
    return raw ? JSON.parse(raw) : null;
  },

  getToken: () => localStorage.getItem('token'),

  saveSession: (token, user) => {
    localStorage.setItem('token', token);
    localStorage.setItem('user', JSON.stringify(user));
  },

  clearSession: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  },
};

export default authService;
