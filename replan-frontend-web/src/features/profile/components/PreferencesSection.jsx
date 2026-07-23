// "Preferences" section. Language/Appearance have no PATCH /users/me
// field — genuinely local-only preferences, persisted via localPrefs.
import { ChevronDown } from 'lucide-react';
import ProfileSectionCard from './ProfileSectionCard';

const LANGUAGES = ['English', 'Arabic'];
const APPEARANCES = ['Light', 'Dark'];

function DropdownRow({ label, value, options, onChange }) {
  return (
    <div className="flex items-center justify-between py-3">
      <span className="flex-1 text-sm font-semibold text-text-primary">{label}</span>
      <div className="relative flex items-center rounded-lg border border-border px-3 py-2">
        <select
          value={value}
          onChange={(e) => onChange(e.target.value)}
          className="appearance-none bg-transparent pr-5 text-sm text-text-primary focus:outline-none"
        >
          {options.map((option) => (
            <option key={option} value={option}>
              {option}
            </option>
          ))}
        </select>
        <ChevronDown size={18} className="pointer-events-none absolute right-2 text-text-muted" />
      </div>
    </div>
  );
}

export default function PreferencesSection({ language, appearance, onLanguageChange, onAppearanceChange }) {
  return (
    <ProfileSectionCard title="PREFERENCES">
      <div className="divide-y divide-divider">
        <DropdownRow label="Language" value={language} options={LANGUAGES} onChange={onLanguageChange} />
        <DropdownRow label="Appearance" value={appearance} options={APPEARANCES} onChange={onAppearanceChange} />
      </div>
    </ProfileSectionCard>
  );
}
