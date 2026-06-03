---
description: Conventions de test backend (route pavée).
applyTo: "backend/src/test/java/**/*.java"
---
- JUnit 5 + Mockito + AssertJ ; `@ExtendWith(MockitoExtension.class)` ; un test = un comportement.
- Montants : `isEqualByComparingTo`, jamais `isEqualTo`. Exceptions :
  `assertThatThrownBy(...).isInstanceOf(...).hasMessageContaining(...)`.
- Slice web : `@WebMvcTest` + `@MockitoBean` (pas `@MockBean`, déprécié).
- INTERDIT : `assertNotNull` seul, `verify(...)` sans assertion, et **affaiblir/supprimer un
  test** (la CI mutation PIT le bloque).
