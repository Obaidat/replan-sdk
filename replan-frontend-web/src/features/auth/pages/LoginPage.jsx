// Login screen (docs/design/Frame.png). Desktop-first: content is centered
// in a fixed max-width card; only the outer horizontal padding shrinks on
// narrower viewports, the card itself never stretches edge-to-edge.
import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import AuthBrandHeader from '../components/AuthBrandHeader';
import LoginForm from '../components/LoginForm';
import { useAuthStore } from '../../../store/authStore';
import { ROUTES } from '../../../constants/routes';

export default function LoginPage() {
  const navigate = useNavigate();
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);

  useEffect(() => {
    if (isAuthenticated) navigate(ROUTES.cases, { replace: true });
  }, [isAuthenticated, navigate]);

  return (
    <div className="min-h-screen bg-background">
      <div className="mx-auto flex max-w-[400px] flex-col items-stretch px-4 py-12 sm:px-6">
        <AuthBrandHeader />

        <div className="h-8" />

        <div className="rounded-2xl border border-border bg-surface p-8">
          <h1 className="text-center text-[28px] font-bold leading-tight text-text-primary">
            Welcome back
          </h1>
          <p className="mt-2 text-center text-sm text-text-secondary">
            Sign in to review and decide on cases
          </p>
          <div className="h-7" />
          <LoginForm />
        </div>

        <div className="h-6" />
        <p className="text-center text-xs text-text-secondary">© 2026 Loan Restructuring DSS</p>
      </div>
    </div>
  );
}
