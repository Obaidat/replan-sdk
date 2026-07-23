// Thin wrapper around window.localStorage, split into two logical stores
// mirroring Flutter's storage abstraction:
//   - secureStorage: sensitive data (auth token, logged-in employee JSON)
//   - localStorage: lightweight, non-sensitive preferences
// The browser has one physical store either way, but keeping the same two
// names/call-shapes as the Flutter source makes the eventual behavior easy
// to audit and keeps call sites expressive about intent.

function safeGet(key) {
  try {
    return window.localStorage.getItem(key);
  } catch {
    return null;
  }
}

function safeSet(key, value) {
  try {
    window.localStorage.setItem(key, value);
  } catch {
    // Storage unavailable (private browsing, quota) — fail silently, same
    // posture as the Flutter services which only ever awaited storage
    // calls without surfacing failures to the UI.
  }
}

function safeRemove(key) {
  try {
    window.localStorage.removeItem(key);
  } catch {
    // no-op
  }
}

export const secureStorage = {
  async writeToken(token) {
    safeSet('secure:auth_token', token);
  },
  async readToken() {
    return safeGet('secure:auth_token');
  },
  async deleteToken() {
    safeRemove('secure:auth_token');
  },
  async write(key, value) {
    safeSet(`secure:${key}`, value);
  },
  async read(key) {
    return safeGet(`secure:${key}`);
  },
  async delete(key) {
    safeRemove(`secure:${key}`);
  },
  async clearAll() {
    safeRemove('secure:auth_token');
    safeRemove('secure:current_user');
  },
};

export const localPrefs = {
  read(key) {
    const raw = safeGet(`local:${key}`);
    if (raw === null) return null;
    try {
      return JSON.parse(raw);
    } catch {
      return raw;
    }
  },
  async write(key, value) {
    safeSet(`local:${key}`, JSON.stringify(value));
  },
  async remove(key) {
    safeRemove(`local:${key}`);
  },
  async clear() {
    // Only ever used for the keys this app writes — avoid nuking secure:*.
    safeRemove('local:keep_signed_in');
    safeRemove('local:language_preference');
    safeRemove('local:appearance_preference');
  },
};
