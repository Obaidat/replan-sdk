// Thin wrapper around a configured Axios instance. Services should import
// `apiClient` from here rather than constructing their own Axios instance —
// mirrors Flutter's core/network/api_client.dart. Not yet called by any
// service (every feature currently talks to its mock service instead) but
// fully wired so swapping a mock service for a real one only means
// changing which service a feature's hook imports.
import axios from 'axios';
import { API_BASE_URL } from '../constants/apiEndpoints';
import { attachAuthInterceptor } from './interceptors/authInterceptor';
import { attachErrorInterceptor } from './interceptors/errorInterceptor';

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
});

attachAuthInterceptor(apiClient);
attachErrorInterceptor(apiClient);

if (import.meta.env.DEV) {
  apiClient.interceptors.request.use((config) => {
    // eslint-disable-next-line no-console
    console.debug('[api] ->', config.method?.toUpperCase(), config.url, config.data ?? '');
    return config;
  });
  apiClient.interceptors.response.use((response) => {
    // eslint-disable-next-line no-console
    console.debug('[api] <-', response.status, response.config.url, response.data);
    return response;
  });
}
