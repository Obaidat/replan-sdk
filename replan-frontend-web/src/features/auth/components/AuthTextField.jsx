// Labeled input reused for the Work email and Password fields
// (docs/design/Frame.png). Border/radius/colors come from Tailwind theme
// tokens (index.css) so this widget never hardcodes a color.
export default function AuthTextField({
  label,
  hintText,
  prefixIcon: PrefixIcon,
  suffixIcon,
  error,
  ...inputProps
}) {
  return (
    <div className="flex flex-col items-stretch">
      <label className="mb-2 text-sm font-semibold text-text-primary">{label}</label>
      <div className="relative flex items-center">
        {PrefixIcon && (
          <PrefixIcon size={20} className="pointer-events-none absolute left-3.5 text-text-muted" />
        )}
        <input
          {...inputProps}
          placeholder={hintText}
          className={`w-full rounded-[10px] border bg-surface py-3.5 text-sm text-text-primary placeholder:text-text-muted focus:outline-none focus:ring-1 ${
            PrefixIcon ? 'pl-11' : 'pl-3.5'
          } ${suffixIcon ? 'pr-11' : 'pr-3.5'} ${
            error ? 'border-danger focus:border-danger focus:ring-danger' : 'border-border focus:border-accent focus:ring-accent'
          }`}
        />
        {suffixIcon && <div className="absolute right-3.5">{suffixIcon}</div>}
      </div>
      {error && <p className="mt-1 text-xs text-danger">{error}</p>}
    </div>
  );
}
