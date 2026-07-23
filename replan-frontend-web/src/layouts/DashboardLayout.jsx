// Shell for every authenticated page: TopNav + scrollable content area.
// Max-width constraint is applied per-page (see ApplicationsPage,
// HistoryPage, CaseDetailsPage, ProfilePage) since each Flutter view used
// a different maxContentWidth — mirroring that per-page rather than
// forcing one value here keeps each page's layout decision local to it.
import { Outlet } from 'react-router-dom';
import TopNav from '../components/TopNav';

export default function DashboardLayout({ active }) {
  return (
    <div className="flex min-h-screen flex-col bg-background">
      <TopNav active={active} />
      <div className="flex-1 overflow-y-auto px-4 py-8 sm:px-8">
        <Outlet />
      </div>
    </div>
  );
}
