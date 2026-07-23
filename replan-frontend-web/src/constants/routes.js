// Route path constants for every screen identified in docs/design/.
// Kept separate from the router setup so features can reference route
// names without importing router wiring — mirrors Flutter's
// core/routes/app_routes.dart.
export const ROUTES = {
  login: '/login',
  cases: '/cases',
  history: '/history',
  profile: '/profile',
  caseDetail: (id) => `/cases/${id}`,
};
