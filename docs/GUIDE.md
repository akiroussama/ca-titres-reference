# Guide express — bosser dans ce repo avec Copilot

**En deux phrases.** Ce repo est une **référence** : l'IA (Copilot ou Claude Code) y suit
**déjà nos conventions**, et une **CI GitLab bloque ses dérives** avant qu'elles entrent.
Tu codes plus vite, sans rejouer les mêmes erreurs.

**Stack (deux mots).** Back **Spring Boot** (Java 17), front **Angular 17**, un écran
**JSF legacy** à migrer. C'est tout ce qu'il faut savoir sur l'app — le reste est dans le code.

---

## Comment tu t'en sers (4 étapes)

1. **Clone, ouvre dans VS Code avec Copilot. Rien à configurer.**
2. Copilot **lit nos règles tout seul** → ses suggestions sortent déjà aux conventions
   (argent en `BigDecimal`, `orElseThrow`, `@MockitoBean`, injection par constructeur…).
3. Pour les tâches courantes, lance un **prompt** dans Copilot Chat (tape `/` + le nom).
4. Tu pousses une **merge request** → la CI **bloque** les conneries (voir plus bas).

---

## Les features Copilot en place

| Feature | Fichier(s) | Ce que ça fait | Toi, tu fais… |
|---|---|---|---|
| **Instructions repo** | `.github/copilot-instructions.md` | règles globales sur **chaque** suggestion | rien (auto) |
| **Instructions ciblées** | `.github/instructions/*.instructions.md` | règles **par dossier** (`applyTo` : Java, Angular, JSF, tests) | rien (auto) |
| **Prompts** | `.github/prompts/*.prompt.md` | tâches prêtes à lancer | `/nom` dans le chat |
| **Agent custom** | `.github/agents/security-reviewer.agent.md` | relecteur **sécurité**, lecture seule | le choisir dans le chat |
| **`AGENTS.md`** | racine | conventions communes, lues par Copilot **et** Claude Code | rien (auto) |

### Les 4 prompts (tape `/` + le nom dans Copilot Chat)
- **`/tests`** — génère une suite JUnit 5 aux conventions (bornes exactes, lit les seuils dans le code).
- **`/refactor-legacy`** — refactore un service **sous filet** (tests de caractérisation d'abord).
- **`/doc-auto`** — Javadoc + message de commit Conventional, **sans rien inventer**.
- **`/code-review`** — revue **sécurité** du diff courant (lecture seule), avant de pousser.

---

## La « boucle de plus » (la CI qui te protège)

Une merge request vire **ROUGE** si elle :
- **affaiblit ou supprime un test** (mutation testing PIT) ;
- met un **montant en `double`** (l'argent reste en `BigDecimal`) ;
- fait un **`findById(...).get()`** (→ `orElseThrow`) ;
- **logue un RIB/IBAN** en clair, ou contient un **secret**.

> L'IA accélère **sur la route pavée**. Si elle en sort, la CI la **ramène**.
> La démo en 10 min : **`docs/DEMO.md`**.

---

## Tu préfères Claude Code ?

Mêmes règles, **zéro config** : `.claude/` contient les `rules` (par dossier), des **hooks**
qui **bloquent en direct** (argent en `double`, IBAN loggé, test supprimé), plus l'agent et le skill.

**Pour aller plus loin** : `README.md` (le repo en un coup d'œil) et `docs/DEMO.md` (la démo).
