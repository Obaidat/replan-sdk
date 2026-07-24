// Endpoint paths exactly as documented in the backend's API spec.
// Single source of truth for URL paths — mirrors Flutter's
// core/constants/api_endpoints.dart. Repositories/services reference these
// constants instead of hardcoding strings.
export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'https://TODO-configure-api-base-url';

export const ApiEndpoints = {
  // Authentication
  login: '/auth/login',
  logout: '/auth/logout',

  // Cases
  cases: '/cases',
  caseById: (id) => `/cases/${id}`,
  caseDecision: (id) => `/cases/${id}/decision`,
  caseNotes: (id) => `/cases/${id}/notes`,
  caseNoteById: (id, noteId) => `/cases/${id}/notes/${noteId}`,

  // History
  history: '/history',

  // Users
  me: '/users/me',
};
