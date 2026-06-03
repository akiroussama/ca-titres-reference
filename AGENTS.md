# AGENTS.md — Titres (référence) : le « README pour agents IA »

> **Standard ouvert** (agents.md / agentskills.io) lu nativement par **GitHub Copilot,
> Claude Code, Cursor, Codex…** Source **canonique** des conventions de ce dépôt : tout
> assistant IA lit ce fichier avant d'agir. `.github/copilot-instructions.md` en reprend
> l'essentiel pour Copilot — garder les deux alignés.

## Le projet
**App de référence Titres** — la « route pavée » : on développe du titres avec l'IA
**sans se faire avoir**. Monorepo : `backend/` (Spring Boot), `frontend/` (Angular),
`legacy-jsf/` (1 écran legacy **à taming**, à ne pas imiter). Métier : ordres de bourse,
épargne salariale, DAT, mobilité — **fictif, zéro donnée réelle**.
Stack : **Java 17 · Spring Boot 3.5.x** (`jakarta.*`) · **Angular 17** · H2 · Maven.

## Build / test / run
- Backend : `cd backend && mvn clean verify` (test + couverture). Lancer : `mvn spring-boot:run`.
- Front : `cd frontend && npm ci && npm test && npm start`.
- e2e : **Playwright** (jamais Selenium flaky).

## Conventions (règles dures)
- **Argent = `BigDecimal`**, JAMAIS `double`/`float`. Arrondis `setScale(2, RoundingMode.HALF_UP)`.
- **Accès données** : `findById(id).orElseThrow(() -> new XxxIntrouvableException(id))`, JAMAIS `.get()`.
- **Requêtes dérivées** Spring Data (pas de `findAll` + filtre mémoire ; pas de SQL concaténé).
- **Injection par constructeur** ; `@Transactional` sur les services qui mutent puis persistent.
- **Logs SLF4J** ; JAMAIS de donnée sensible en clair (RIB, IBAN, identifiant client).
- **DTO (record) au web**, pas l'entité JPA exposée. Constantes nommées (pas de nombres magiques).
- **Noms métier en français** (`executerOrdre`, `calculerAgios`).

## Tests
- JUnit 5 + Mockito + AssertJ. Un test = un comportement ; nom = comportement ; `@DisplayName` en français.
- **Assertion qui mord** : valeur exacte ou exception attendue
  (`assertThatThrownBy(...).isInstanceOf(...).hasMessageContaining("...")`). Montants :
  `isEqualByComparingTo`, jamais `isEqualTo`. Slice web : `@WebMvcTest` + **`@MockitoBean`** (pas `@MockBean`, déprécié).
- **INTERDIT** : `assertNotNull` seul, `verify(...)` sans assertion, **supprimer/affaiblir un test**.

## La CI bloque (rappel — `docs/SPEC.md` §6)
Une MR vire **rouge** si elle affaiblit un test (**mutation PIT**), met un montant en
`double`, logue un RIB/IBAN, ajoute un `findById().get()`, baisse la couverture, ou
contient un secret (Secret Detection + règle IBAN-FR). Les hooks locaux
(`.claude/hooks/`) **doublent** la CI (ceinture + bretelles).

## Garde-fous agent
- `git commit` **avant** toute boucle agentique ; un commit vert par étape de refactor.
- Ne JAMAIS supprimer ni affaiblir un test pour verdir. **Relire le diff des tests en premier.**
- Refactor = **comportement inchangé**. Le code de `legacy-jsf/` est **legacy à taming**,
  hors de la route pavée (il est l'exercice, pas le modèle).
