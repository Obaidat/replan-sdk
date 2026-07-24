// Maps every Axios error to a typed AppException so services never need to
// inspect status codes or Axios internals directly — mirrors Flutter's
// core/network/interceptors/error_interceptor.dart.
import {
  NetworkException,
  ServerException,
  UnauthorizedException,
  UnknownException,
} from '../../utils/networkExceptions';
import { secureStorage, localPrefs } from '../../utils/storage';
import { StorageKeys } from '../../constants/storageKeys';
import { ApiEndpoints } from '../../constants/apiEndpoints';
import { useAuthStore } from '../../store/authStore';

// com.replan.common.GlobalExceptionHandler always shapes error bodies as
// {"error": "..."} (plus a "fields" map for validation errors) — never
// "message" — so every handler's text (404s, validation, bad credentials,
// AI/service failures) is read from `error`.
function extractMessage(error) {
  const data = error.response?.data;
  if (data && typeof data === 'object' && typeof data.error === 'string') {
    return data.error;
  }
  return null;
}

function mapError(error) {
  if (error.code === 'ECONNABORTED' || !error.response) {
    return new NetworkException();
  }
  const statusCode = error.response.status;
  if (statusCode === 401) return new UnauthorizedException();
  if (statusCode >= 500) return new ServerException(undefined, statusCode);
  return new UnknownException(extractMessage(error) ?? 'Request failed.', statusCode);
}

// A 401 from any authenticated endpoint means the session is no longer
// valid (expired/rejected token) — clear it and let ProtectedRoute's
// reactive isAuthenticated check redirect to /login on next render. The
// login endpoint itself is excluded: a bad-credentials 401 there is a form
// validation result, not a session expiry, and must not clear/redirect.
function isLoginRequest(config) {
  return config?.url === ApiEndpoints.login;
}

async function handleUnauthorized() {
  await secureStorage.clearAll();
  await localPrefs.remove(StorageKeys.keepSignedIn);
  useAuthStore.getState().signOut();
}

export function attachErrorInterceptor(instance) {
  instance.interceptors.response.use(
    (response) => response,
    (error) => {
      if (error.response?.status === 401 && !isLoginRequest(error.config)) {
        handleUnauthorized();
      }
      return Promise.reject(mapError(error));
    }
  );
}
