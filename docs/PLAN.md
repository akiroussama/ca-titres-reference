# PLAN — Application de référence CA Titres (ultra-détaillé)

> Dérivé de `SPEC.md` (validée). **Règle d'or : 1 étape = 1 commit = 1 pipeline
> GitLab.** Walking skeleton d'abord (la boucle CI **verte**), **legacy en dernier**.
> Rien n'est compilé ici → **le pipeline GitLab fait foi** (SPEC §7). Aucune affirmation
> « vert » sans le pipeline.

## Décisions figées (avant la 1re ligne)
- **Monorepo unique** : `backend/` (Maven) + `frontend/` (Angular) + `legacy-jsf/` +
  `.gitlab/` + `docs/`, **un seul `.gitlab-ci.yml`** à la racine.
- **Java 17** · **Spring Boot 3.2.x** (figer le **dernier patch 3.2.x** — vérifier via
  context7 au moment d'écrire le `pom`, **jamais « latest »** qui casserait l'hypothèse
  `jakarta.*` du module JSF) · **Angular 17.x** (figer le minor).
- Package **neutre** `fr.formation.titres`. H2 (profil dev), schéma Postgres-ready.

---

## Phase 0 — Walking skeleton : la BOUCLE CI verte (priorité absolue)
Objectif : le pipeline passe **vert** sur le tronc le plus fin, **avant toute largeur
métier**. On prouve la boucle, pas le métier.

- **0.1 — squelette repo + 1 endpoint trivial.** Arbo monorepo ; `backend/pom.xml`
  (Spring Boot 3.2.x vérifié context7) ; 1 entité `OrdreBourse` (id, codeClient, statut,
  `montant` **BigDecimal**) ; 1 `OrdreRepository` ; 1 `OrdreService.creer()` ; 1
  `OrdreController` (`POST`/`GET /api/ordres`) ; 1 test JUnit (`creer → RECU`) ;
  `application.yml` (H2) ; `.gitignore`. → commit.
- **0.2 — `.gitlab-ci.yml` minimal (build + test) → 1er pipeline vert.** Stages
  `build`, `test` ; image `maven:3.9-eclipse-temurin-17` ; cache `.m2` ;
  `build: mvn -B clean compile` ; `test: mvn -B test` + JaCoCo ; `rules` MR + branche par
  défaut. **Le pipeline DOIT être vert** (1re vérification réelle).
- **0.3 — front Angular minimal + job `ng`.** Angular 17 standalone, composant
  `liste-ordres` qui `GET /api/ordres` (proxy `/api`) ; job `frontend` :
  `npm ci && ng build && ng test --watch=false` (cache npm). → pipeline vert (back+front).

**Sortie de phase 0** : un pipeline vert minimal. Tant qu'il n'est pas vert, **on
n'avance pas**.

---

## Phase 1 — Les GATES (« la boucle de plus ») sur le skeleton vert
Méthode par gate : (a) l'ajouter, (b) prouver **vert** sur le code propre, (c) prouver
**rouge** sur une violation jetable (qu'on retire ensuite), (d) commit. **1 gate = 1
commit/1 pipeline.**

- **1.1 — gate couverture (JaCoCo).** Seuil via `jacoco:check` (`rules` de couverture
  ligne/branche) **ou** `coverage:` regex + script de seuil. Démo rouge si on baisse.
  *Note : la « Coverage check approval rule » est **Ultimate** ; sinon, seuil par script.*
- **1.2 — gate mutation (PIT) = LE vrai anti-affaiblissement.** `pitest-maven`,
  **scopé** (`targetClasses = fr.formation.titres.ordres.*` ou classes changées —
  **PAS tout le projet**, sinon pipeline interminable) ; `mutationThreshold` (ex. 75 %) ;
  **budget temps documenté** (objectif < ~2-3 min sur le scope). C'est ce gate qui tient :
  une assertion affaiblie (`isEqualByComparingTo` → `isNotNull`) laisse **survivre un
  mutant** → score baisse → **rouge**. Démo : affaiblir une assertion → PIT rouge.
  → L'« assertion-count » (le diff MR ne réduit pas le nb d'asserts) reste une
  **heuristique best-effort secondaire**, explicitement notée comme telle (gameable :
  renommer un test, supprimer un test mort, ou affaiblir sans réduire le compte la
  contournent — c'est **PIT** qui fait foi).
- **1.3 — gates grep garde-fous (scopés `backend/src/main/java` + allowlist).** Un
  script `ci/gate-ai-guardrails.sh` (`exit 1` si motif) :
  - `no-double-money` : `\b(double|float)\b.*(montant|frais|agios|solde)` ;
  - `no-rib-log` : `log\.[a-z]+\(.*\b(rib|iban)\b` (insensible casse) ;
  - `no-get-optional` : `findById\([^)]*\)\.get\(\)`.
  **Scope dur** : `backend/src/main/java` **uniquement**. **Allowlist explicite** (sinon
  rouge dès J1 — même faux-positif que « le linter contient le pattern qu'il cherche ») :
  - **exclure** `legacy-jsf/` (c'est **l'appât étiqueté**, pas la route pavée) ;
  - **exclure** les fichiers d'**instructions** (`AGENTS.md`, `*.instructions.md`,
    prompts) qui **décrivent** les patterns interdits (« jamais de `double` ») ;
  - **exclure** les tests. Démo : `double montant` dans un service → rouge ; retiré → vert.
- **1.4 — sécurité native GitLab (pas de bolt-on).**
  `include: - template: Jobs/Secret-Detection.gitlab-ci.yml` (+ SAST + Dependency
  Scanning) ; **custom ruleset** `.gitlab/secret-detection-ruleset.toml` (passthrough
  fichier) → `extended-gitleaks-config.toml` (`[extend]` + règle `iban-fr-en-clair`,
  cf SPEC §6). Démo : IBAN en clair dans `data.sql` → Secret Detection **rouge**.
- **1.5 — bloquer le merge sur gate rouge.** Merge request pipelines requis ;
  `CODEOWNERS` + règles d'approbation ; « merge when pipeline succeeds ». Vérifier le
  wiring sur la doc GitLab au moment du setup.

**Sortie de phase 1** : un dev ne PEUT plus merger une connerie de l'IA. La boucle existe.

---

## Phase 2 — Lifter les artefacts IA (workflow dev — zéro setup au clone)
On **copie les artefacts déjà validés** (ne pas réécrire), en adaptant les chemins au
monorepo. Chacun = 1 commit.
- **2.1 Instructions** : `AGENTS.md` (racine) + `.github/copilot-instructions.md` +
  `.github/instructions/{java-spring,angular,jsf-legacy,tests}.instructions.md`
  (path-scopées `applyTo`) + `.claude/rules/*.md` (jumeau `paths:`).
- **2.2 Skills** : `generer-test-junit`, `caracteriser-legacy` (`.github/skills/` +
  `.claude/skills/`).
- **2.3 Agent** : `security-reviewer` (`.github/agents/*.agent.md` + `.claude/agents/*.md`).
- **2.4 Hooks locaux** : `protect-tests.js` + `protect-bank-rules.js` + `settings.json`
  (`.claude/hooks/`). *Doublent la CI (ceinture + bretelles).*
- **2.5 Prompts** : `.github/prompts/{tests,refactor-legacy,migration-jsf-angular,doc-auto,code-review}.prompt.md`.
- **2.6 README racine** : « la route pavée », clone + Copilot, la boucle CI expliquée.
- **Vérif** : confirmer que les fichiers d'instructions (qui **citent** `double`/`rib`)
  sont bien dans l'**allowlist** du gate 1.3 → pipeline reste vert.

---

## Phase 3 — Profondeur métier (1 filière complète, puis option 2e)
- **3.1 Ordres complet** : `executerOrdre` (frais par palier + agios > 30 j), exceptions
  métier, tests paramétrés (paliers + **bornes**), **valeurs prouvées par harnais Java
  (`javac`/`java`) AVANT commit** (technique éprouvée). PIT au-dessus du seuil.
- **3.2 Front Angular** : liste + détail des ordres (consomme l'API).
- **3.3 (option) Épargne salariale / arbitrage** : 2e filière, même rigueur.
- Chaque sous-étape : **pipeline vert + PIT ≥ seuil**.

---

## Phase 4 — La zone legacy contenue (EN DERNIER — c'est l'appât)
Les gates **doivent déjà être verts** avant d'introduire le legacy (sinon on ne distingue
plus « gate marche » de « skeleton cassé »).
- **4.1** `legacy-jsf/` : 1 écran JSF (`DossierBean`) avec **2-3 dettes** (SQL concaténé,
  responsabilités mêlées) + `legacy-jsf/README.md` : « ⚠ **legacy à taming** — ne pas
  imiter ; exercice de compréhension + cible de migration ».
- **4.2** Confirmer que les gates **l'excluent** (allowlist 1.3) → le legacy n'est **pas**
  censé respecter la route pavée, et le pipeline reste **vert**. Décision documentée :
  le legacy est **hors-gate**, étiqueté.
- **4.3 (atelier)** migration JSF → Angular d'un bout (un prompt + le composant équivalent).

---

## Phase 5 — Finition & démo
- **5.1** README « pourquoi c'est LA référence » : la boucle, les gates, comment l'étendre.
- **5.2** `docs/DEMO.md` : le scénario *« je demande une connerie à Copilot → la CI la
  bloque »* (le pitch qui décroche les sessions avancées).
- **5.3** `preparer-push-public` si usage portfolio public (audit nom banque).

---

## Méthode à chaque étape (la discipline — non négociable)
- **1 étape = 1 commit = 1 pipeline.** On **lit** le pipeline. Jamais « vert » sans lui.
- **SOTA ciblé** quand une techno précise est en jeu : **vérifier via context7** les
  versions/API **au moment d'écrire** les fichiers de build (pas de mémoire) ; figer les
  versions.
- **Self-review + anti-hallucination** : valeurs métier par **harnais Java** ; config
  GitLab **vérifiée sur doc** ; chaque gate **testé rouge-puis-vert**.
- **Anti-ERREUR #2** : pas de largeur avant la boucle verte ; legacy en dernier ; YAGNI.

## Risques & mitigations
| Risque | Mitigation |
|---|---|
| Pas de Maven ici | 1er pipeline GitLab = la vérif (assumé, SPEC §7) |
| PIT lent en CI | scope (package/changed) + budget temps < ~3 min |
| Greps faux-positifs (dettes pédago, instructions) | scope `src/main` + allowlist (legacy, instructions, tests) |
| Drift de versions (jakarta cassé) | context7 au build, versions figées |
| Coverage approval rule = Ultimate | fallback seuil par script si pas Ultimate |
| Legacy introduit trop tôt | Phase 4 stricte, gates verts d'abord |
