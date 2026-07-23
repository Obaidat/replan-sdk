// Zustand store for authentication/session state — the ONLY kind of state
// this app keeps in Zustand per the architecture brief (auth, logged-in
// user, sidebar, theme). Server data itself (cases, history, profile
// details) always lives in React Query, never duplicated here.
import { create } from 'zustand';
import { secureStorage } from '../utils/storage';
import { StorageKeys } from '../constants/storageKeys';

export const useAuthStore = create((set) => ({
  // Hydrated by AppInitializer on boot from secureStorage; undefined means
  // "not yet checked", null means "checked, signed out".
  employee: undefined,
  isAuthenticated: false,

  async hydrate() {
    const token = await secureStorage.readToken();
    if (!token) {
      set({ employee: null, isAuthenticated: false });
      return;
    }
    const raw = await secureStorage.read(StorageKeys.currentUser);
    let employee = null;
    if (raw) {
      try {
        employee = JSON.parse(raw);
      } catch {
        employee = null;
      }
    }
    set({ employee, isAuthenticated: true });
  },

  signIn(employee) {
    set({ employee, isAuthenticated: true });
  },

  signOut() {
    set({ employee: null, isAuthenticated: false });
  },

  setEmployee(employee) {
    set({ employee });
  },
}));
