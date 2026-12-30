import api from './api';

export async function registerUser(payload) {
  const response = await api.post('/auth/register', payload);
  return response.data;
}

export async function loginUser(payload) {
  const response = await api.post('/auth/login', payload);
  return response.data;
}

export async function getCurrentUser() {
  const response = await api.get('/users/me');
  return response.data;
}

export async function updateCurrentUser(payload) {
  const response = await api.put('/users/me', payload);
  return response.data;
}
