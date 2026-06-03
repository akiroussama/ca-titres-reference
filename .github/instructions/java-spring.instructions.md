---
description: Conventions backend Java/Spring du repo Titres.
applyTo: "backend/src/main/java/**/*.java"
---
- Argent = `BigDecimal`, jamais `double`/`float`. `setScale(2, RoundingMode.HALF_UP)`.
- `findById(id).orElseThrow(() -> new XxxIntrouvableException(id))`, jamais `.get()`.
- Requêtes dérivées Spring Data ; pas de `findAll` + filtre mémoire ; pas de SQL concaténé.
- Injection par constructeur ; `@Transactional` sur les services qui mutent puis persistent.
- DTO (record) au web, pas l'entité JPA exposée ; constantes nommées (pas de nombres magiques).
