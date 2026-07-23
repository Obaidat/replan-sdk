// Full-width primary button with a built-in loading state, used for the
// "Sign in" action (docs/design/Frame.png).
import { ArrowRight } from 'lucide-react';

export default function AuthPrimaryButton({ label, isLoading, ...buttonProps }) {
  return (
    <button
      type="submit"
      disabled={isLoading}
      {...buttonProps}
      className="flex w-full items-center justify-center gap-2 rounded-[10px] bg-primary px-5 py-4 text-sm font-semibold text-on-primary transition-opacity disabled:opacity-60"
    >
      {isLoading ? (
        <span className="h-5 w-5 animate-spin rounded-full border-2 border-on-primary/30 border-t-on-primary" />
      ) : (
        <>
          <span>{label}</span>
          <ArrowRight size={18} />
        </>
      )}
    </button>
  );
}
