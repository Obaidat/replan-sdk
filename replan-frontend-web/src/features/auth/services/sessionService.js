// Shared logout mechanics, callable from anywhere in the app — the Profile
// page's own "Log out" action and the account menu shown in every page's
// top nav both call this directly, rather than duplicating the same
// clear-storage-and-navigate logic in three places. Mirrors Flutter's
// features/auth/services/session_service.dart.
import { apiAuthService } from './apiAuthService';
import { secureStorage } from '../../../utils/storage';
import { localPrefs } from '../../../utils/storage';
import { StorageKeys } from '../../../constants/storageKeys';
import { useAuthStore } from '../../../store/authStore';

export async function performLogout(navigate) {
  try {
    await apiAuthService.logout();
  } catch {
    // A failed server-side logout call must never trap the user signed in
    // — local session is cleared regardless.
  }

  await secureStorage.clearAll();
  await localPrefs.remove(StorageKeys.keepSignedIn);
  useAuthStore.getState().signOut();
  navigate('/login', { replace: true });
}
