---
paths:
  - "backend/src/test/java/**/*.java"
---
# Tests (ne jamais affaiblir)
- JUnit 5 + Mockito + AssertJ ; `isEqualByComparingTo` pour les montants ; assertion qui mord.
- Slice web : `@WebMvcTest` + `@MockitoBean`.
- INTERDIT : `assertNotNull` seul, `verify` sans assertion, **affaiblir/supprimer un test** pour verdir.
