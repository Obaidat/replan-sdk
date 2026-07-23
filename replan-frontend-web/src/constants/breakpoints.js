// Layout breakpoints for the desktop-first responsive shell — mirrors
// Flutter's core/constants/app_breakpoints.dart.
export const BREAKPOINTS = {
  mobile: 600,
  tablet: 1024,
  desktop: 1440,
};

export const isDesktop = (width) => width >= BREAKPOINTS.tablet;
export const isTablet = (width) => width >= BREAKPOINTS.mobile && width < BREAKPOINTS.tablet;
export const isMobile = (width) => width < BREAKPOINTS.mobile;
