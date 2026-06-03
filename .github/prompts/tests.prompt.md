---
mode: agent
description: Génère une suite de tests JUnit 5 aux conventions maison pour un service Java.
---
Génère la suite de tests JUnit 5 de la classe `${input:classe}` du backend, aux
conventions du repo (voir `AGENTS.md`) :
- Mockito (`@ExtendWith(MockitoExtension.class)`, `@Mock`/`@InjectMocks`), AssertJ.
- Montants comparés avec `isEqualByComparingTo`, jamais `isEqualTo`.
- Exceptions : `assertThatThrownBy(...).isInstanceOf(...).hasMessageContaining(...)`.
- Un `@ParameterizedTest` / `@CsvSource` pour les paliers, **avec les bornes exactes**.
- Lis les seuils/taux **dans le code**, ne les invente pas.
N'affaiblis ni ne supprime aucun test existant (la CI mutation le bloquerait de toute façon).
