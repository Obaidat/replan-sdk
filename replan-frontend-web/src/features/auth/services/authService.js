// Contract for the Authentication domain (POST /auth/login,
// POST /auth/logout, GET /users/me, PATCH /users/me). Hooks depend on this
// shape only, never on a concrete implementation — mirrors Flutter's
// features/auth/repositories/auth_repository.dart.
//
// Real implementation: ./apiAuthService.js (talks to the Spring Boot
// backend via ../../../api/apiClient).
//
// features/auth/hooks/* and features/profile/hooks/* import apiAuthService
// directly from ./apiAuthService — swap that single import per consumer to
// point at a different implementation later.
