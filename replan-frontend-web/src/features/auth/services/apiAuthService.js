// Real implementation of the Authentication domain contract described in
// authService.js — POST /auth/login, POST /auth/logout, GET /users/me,
// PATCH /users/me — talking to the Spring Boot backend through apiClient.
import { apiClient } from '../../../api/apiClient';
import { ApiEndpoints } from '../../../constants/apiEndpoints';

export const apiAuthService = {
  async login({ email, password }) {
    const { data } = await apiClient.post(ApiEndpoints.login, { email, password });
    return data; // { token, employee }
  },

  async logout() {
    await apiClient.post(ApiEndpoints.logout);
  },

  async getCurrentUser() {
    const { data } = await apiClient.get(ApiEndpoints.me);
    return data;
  },

  async updateProfile(payload) {
    const { data } = await apiClient.patch(ApiEndpoints.me, payload);
    return data;
  },
};
