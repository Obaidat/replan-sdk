// Minimal shell with no TopNav — used only by Case Details
// (docs/design/Case Review Page.png shows its own back-link instead of the
// shared nav bar other pages use). Mirrors Flutter's
// features/cases/views/case_details_view.dart, whose Scaffold body has no
// top-nav widget at all.
import { Outlet } from 'react-router-dom';

export default function BareLayout() {
  return (
    <div className="min-h-screen bg-background">
      <div className="px-4 py-8 sm:px-8">
        <Outlet />
      </div>
    </div>
  );
}
