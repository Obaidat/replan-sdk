// Key names used across storage layers. Centralized here so no feature
// ever hardcodes a raw string key — mirrors Flutter's
// core/constants/storage_keys.dart.
export const StorageKeys = {
  // "Secure" storage — sensitive data (auth token, logged-in employee).
  authToken: 'auth_token',
  currentUser: 'current_user',

  // Local storage — lightweight, non-sensitive preferences.
  keepSignedIn: 'keep_signed_in',
  languagePreference: 'language_preference',
  appearancePreference: 'appearance_preference',
};
