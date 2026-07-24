// Real implementation of the Cases/Case Details/History domain contract
// described in casesService.js — GET /cases, GET /cases/{id},
// PATCH /cases/{id}, POST /cases/{id}/decision, POST /cases/{id}/notes,
// GET /history — talking to the Spring Boot backend through apiClient.
// Query objects are forwarded as-is: `search`/`priority`/`status`/`page`/
// `pageSize` (cases) and `search`/`decisionType`/`page`/`pageSize` (history)
// are documented query params the backend reads; any extra client-only
// fields (`sortBy`/`sortDescending`/`dateRange`) are simply not documented
// query params, so the backend ignores them rather than the client
// filtering/sorting/paginating locally.
import { apiClient } from '../../../api/apiClient';
import { ApiEndpoints } from '../../../constants/apiEndpoints';

export const apiCasesService = {
  async getCases(query) {
    const { data } = await apiClient.get(ApiEndpoints.cases, { params: query });
    return data;
  },

  async getCaseById(id) {
    const { data } = await apiClient.get(ApiEndpoints.caseById(id));
    return data;
  },

  async updateCase(id, payload) {
    const { data } = await apiClient.patch(ApiEndpoints.caseById(id), payload);
    return data;
  },

  async submitDecision(id, payload) {
    const { data } = await apiClient.post(ApiEndpoints.caseDecision(id), payload);
    return data;
  },

  async cancelDecision(id) {
    const { data } = await apiClient.delete(ApiEndpoints.caseDecision(id));
    return data;
  },

  async getNotes(id) {
    const { data } = await apiClient.get(ApiEndpoints.caseNotes(id));
    return data;
  },

  async addNote(id, payload) {
    const { data } = await apiClient.post(ApiEndpoints.caseNotes(id), payload);
    return data;
  },

  async updateNote(id, noteId, payload) {
    const { data } = await apiClient.put(ApiEndpoints.caseNoteById(id, noteId), payload);
    return data;
  },

  async deleteNote(id, noteId) {
    await apiClient.delete(ApiEndpoints.caseNoteById(id, noteId));
  },

  async getHistory(query) {
    const { data } = await apiClient.get(ApiEndpoints.history, { params: query });
    return data;
  },
};
