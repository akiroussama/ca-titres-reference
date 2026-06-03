---
paths:
  - "backend/src/main/java/**/*.java"
---
# Argent & accès données (backend)
- Montants en `BigDecimal`, jamais `double`/`float` ; `setScale(2, RoundingMode.HALF_UP)`.
- `findById(id).orElseThrow(...)`, jamais `.get()` ; requêtes dérivées Spring Data (pas de `findAll` + filtre mémoire).
- Injection par constructeur ; `@Transactional` sur les mutations ; DTO (record) au web.
