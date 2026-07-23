// Routing table — every screen identified in docs/design/ is registered
// here. Mirrors Flutter's core/routes/app_pages.dart.
import { Routes, Route, Navigate } from 'react-router-dom';
import ProtectedRoute from './ProtectedRoute';
import DashboardLayout from '../layouts/DashboardLayout';
import BareLayout from '../layouts/BareLayout';
import LoginPage from '../features/auth/pages/LoginPage';
import ApplicationsPage from '../features/applications/pages/ApplicationsPage';
import CaseDetailsPage from '../features/case-details/pages/CaseDetailsPage';
import HistoryPage from '../features/history/pages/HistoryPage';
import ProfilePage from '../features/profile/pages/ProfilePage';
import { ROUTES } from '../constants/routes';

export default function AppRouter() {
  return (
    <Routes>
      <Route path={ROUTES.login} element={<LoginPage />} />

      <Route element={<ProtectedRoute />}>
        <Route element={<DashboardLayout active="cases" />}>
          <Route path={ROUTES.cases} element={<ApplicationsPage />} />
        </Route>
        <Route element={<DashboardLayout active="history" />}>
          <Route path={ROUTES.history} element={<HistoryPage />} />
        </Route>
        <Route element={<DashboardLayout active={null} />}>
          <Route path={ROUTES.profile} element={<ProfilePage />} />
        </Route>
        <Route element={<BareLayout />}>
          <Route path="/cases/:id" element={<CaseDetailsPage />} />
        </Route>
      </Route>

      <Route path="/" element={<Navigate to={ROUTES.cases} replace />} />
      <Route path="*" element={<Navigate to={ROUTES.cases} replace />} />
    </Routes>
  );
}
