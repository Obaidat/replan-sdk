// Guards every authenticated route exactly as if a real backend existed:
// no valid session in secure storage -> redirect to /login. Uses Protected
// Routes the same way the Flutter source's task brief specifies
// ("Use Protected Routes exactly as if a real backend existed").
import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuthStore } from '../store/authStore';
import { ROUTES } from '../constants/routes';

export default function ProtectedRoute() {
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);
  const employee = useAuthStore((s) => s.employee);
  const location = useLocation();

  // employee === undefined means AppInitializer hasn't hydrated yet.
  if (employee === undefined) return null;

  if (!isAuthenticated) {
    return <Navigate to={ROUTES.login} replace state={{ from: location }} />;
  }

  return <Outlet />;
}
