// Attaches the bearer token to every outgoing request, when one is present
// — mirrors Flutter's core/network/interceptors/auth_interceptor.dart.
import { secureStorage } from '../../utils/storage';

export function attachAuthInterceptor(instance) {
  instance.interceptors.request.use(async (config) => {
    const token = await secureStorage.readToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  });
}
