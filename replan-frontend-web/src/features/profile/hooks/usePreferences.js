// Local-only Language/Appearance preferences — no PATCH /users/me field
// exists for either, so they're persisted via localPrefs only (mirrors
// Flutter's use of LocalStorageService + the reserved storage keys). NOTE:
// only a light theme exists today — selecting "Dark" persists the choice
// but has no visual effect yet, matching the Flutter source's own caveat.
import { useState } from 'react';
import { localPrefs } from '../../../utils/storage';
import { StorageKeys } from '../../../constants/storageKeys';

export function usePreferences() {
  const [language, setLanguageState] = useState(
    () => localPrefs.read(StorageKeys.languagePreference) ?? 'English'
  );
  const [appearance, setAppearanceState] = useState(
    () => localPrefs.read(StorageKeys.appearancePreference) ?? 'Light'
  );

  const setLanguage = (value) => {
    setLanguageState(value);
    localPrefs.write(StorageKeys.languagePreference, value);
  };

  const setAppearance = (value) => {
    setAppearanceState(value);
    localPrefs.write(StorageKeys.appearancePreference, value);
  };

  return { language, setLanguage, appearance, setAppearance };
}
