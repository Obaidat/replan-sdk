// Drives the Login form's submit action: calls apiAuthService, persists
// the session, updates the auth store, and reports success/failure to the
// caller — mirrors Flutter's features/auth/controllers/login_controller.dart
// (submit()). Field-level validation lives in the form itself via
// react-hook-form rules (see LoginForm.jsx) rather than here, since RHF is
// the idiomatic place for that in React.
import { useMutation } from '@tanstack/react-query';
import { apiAuthService } from '../services/apiAuthService';
import { secureStorage, localPrefs } from '../../../utils/storage';
import { StorageKeys } from '../../../constants/storageKeys';
import { useAuthStore } from '../../../store/authStore';

export function useLogin() {
  return useMutation({
    mutationFn: async ({ email, password, keepSignedIn }) => {
      const response = await apiAuthService.login({ email, password });
      await secureStorage.writeToken(response.token);
      await secureStorage.write(StorageKeys.currentUser, JSON.stringify(response.employee));
      await localPrefs.write(StorageKeys.keepSignedIn, keepSignedIn);
      useAuthStore.getState().signIn(response.employee);
      return response;
    },
  });
}
