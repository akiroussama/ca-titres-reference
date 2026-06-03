---
description: Conventions front Angular du repo Titres.
applyTo: "frontend/src/**/*.ts"
---
- Angular 17 **standalone** ; TypeScript **strict** ; pas de `any`.
- Composants standalone ; services injectés ; `HttpClient` pour l'API (proxy `/api`).
- Tests Jasmine/Jest ; un comportement par test ; pas d'attente magique (auto-wait).
