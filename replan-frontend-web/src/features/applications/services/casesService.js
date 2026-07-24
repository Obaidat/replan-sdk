// Contract for the Cases/Case Details/History domain (GET /cases,
// GET /cases/{id}, PATCH /cases/{id}, POST /cases/{id}/decision,
// DELETE /cases/{id}/decision, GET/POST /cases/{id}/notes,
// PUT/DELETE /cases/{id}/notes/{noteId}, GET /history). Hooks across the applications,
// case-details and history features all depend on this shape only, never
// on a concrete implementation — mirrors Flutter's
// features/cases/repositories/cases_repository.dart.
//
// Real implementation: ./apiCasesService.js (talks to the Spring Boot
// backend via ../../../api/apiClient).
//
// Every hook in applications/case-details/history imports apiCasesService
// directly from ./apiCasesService — swap that single import per consumer
// to point at a different implementation later.
