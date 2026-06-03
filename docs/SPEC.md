# SPEC — Application de référence « CA Titres » (sandbox IA + CI garde-fous)

> Statut : **proposée, à valider** (Oussama) avant le plan, puis le code.
> Périmètre figé avec l'utilisateur : tranche verticale focalisée · domaine titres
> enrichi · IA = workflow dev **uniquement** (pas de LLM au runtime) · CI **GitLab**.

## 0. En une phrase
Un repo **de référence** (la « route pavée ») pour développer du **titres** chez CA
avec **GitHub Copilot** sans se faire avoir : structure exemplaire + **tous les
garde-fous IA côté dev** + une **CI GitLab qui BLOQUE les conneries de l'IA au merge
request**. Une zone **legacy contenue** sert de cible (ce que la CI attrape / ce qu'on
migre), jamais de modèle à copier.

## 1. Vision & critères de succès
But : devenir **la bible / sandbox / référence** des équipes CA Titres, et un actif de
démonstration pour décrocher des sessions avancées.

Critères de succès **vérifiables** :
1. **La boucle de plus** : le pipeline GitLab passe **vert** sur le walking skeleton, et
   il **refuse (rouge)** une MR qui : (a) **affaiblit/supprime un test**, (b) met un
   **montant en `double`/`float`**, (c) **logue un RIB/IBAN**, (d) introduit un
   `findById(...).get()`, (e) **baisse la couverture / le mutation score** sous le
   seuil, (f) contient un **secret**.
2. **Zéro setup IA** : un dev clone, ouvre Copilot, et hérite des conventions + skills +
   agent reviewer + hooks + **bibliothèque de prompts** — rien à configurer.
3. **Légende claire** : la zone legacy est **étiquetée « à taming »**, jamais ambiguë
   sur « à imiter » vs « à corriger/migrer ».

## 2. Périmètre — tranche verticale focalisée (profondeur > largeur)
Domaine : **titres** (ordres de bourse, épargne salariale, DAT, mobilité bancaire),
**enrichis** (pas copiés du gym).

**Construction par paliers** (cf. §7, walking skeleton d'abord) :
- **Palier 0 — walking skeleton** : **UNE** filière minimale bout-en-bout (ordres de
  bourse : 1 entité, 1 repository, 1 service, 1 endpoint REST, 1 test, 1 composant
  Angular qui l'affiche) dont **le seul rôle est de faire passer TOUS les gates CI au
  vert**. Aucune largeur métier tant que la boucle n'est pas verte.
- **Palier 1-2 — profondeur** : compléter ordres de bourse (frais par palier + agios),
  puis **1 filière de plus** (épargne salariale / arbitrage). DAT + mobilité = backlog,
  pas le slice initial.
- **La zone legacy contenue** : **1 écran JSF** (consultation d'un dossier titres) avec
  **2-3 dettes étiquetées** (SQL concaténé, responsabilités mêlées) — la **cible** des
  garde-fous et de la **migration JSF → Angular**.

## 3. Fonctionnel (le slice)
- **Ordres de bourse** : créer un ordre (RECU), l'exécuter (frais de courtage par palier
  + agios si > 30 j), lister par client. Statuts `RECU/EXECUTE/BLOQUE`. Argent =
  `BigDecimal`, exceptions métier (`OrdreIntrouvableException`).
- **Épargne salariale (palier 2)** : arbitrage d'un avoir vers un fonds cible, frais par
  palier, statut `ARBITRAGE_EN_COURS`.
- **Écran legacy JSF** : consultation read-only d'un dossier (Bean JSF avec SQL concaténé
  + 3 responsabilités) — **labellisé legacy**, sert l'atelier « comprendre / migrer ».
- **Front Angular** : liste + détail des ordres (consomme l'API REST), TS strict.
- **Pas de LLM au runtime** (décision figée) : aucune dépendance LLM dans le code applicatif.

## 4. Architecture
- **Backend** : Java 17 · Spring Boot 3.2.x (`jakarta.*`) · Maven · H2 (profil dev) +
  schéma Postgres-ready · couches `web`/`service`/`repository`/`domain` · injection par
  constructeur · `@Transactional` sur les services qui mutent · SLF4J (jamais de donnée
  sensible en clair).
- **Legacy** : 1 module **JSF 2.3 / PrimeFaces**, **isolé** (`legacy-jsf/`), l'écran à
  taming. Étiqueté, non étendu.
- **Front** : Angular 17 standalone · TS strict · appelle l'API via un proxy `/api`.
- **Tests** : JUnit 5 + Mockito + AssertJ (back, `isEqualByComparingTo` pour les
  montants) · Jasmine/Jest (front) · **Playwright** pour l'e2e (jamais Selenium flaky).
- **Données** : jeu de données **fictif, anonymisé** (zéro donnée réelle ; IBAN de test
  marqués comme tels et **interdits en clair par la CI**).

## 5. Intégration IA — workflow dev (on RÉUTILISE les artefacts déjà validés)
> Principe : **lifter** dans ce repo les artefacts **déjà testés** cette semaine, pas
> les réécrire. Le neuf à créer = la CI GitLab (§6) + le squelette d'app propre.

| Levier | Fichier(s) | Origine |
|---|---|---|
| Instructions | `AGENTS.md` + `.github/copilot-instructions.md` + `.github/instructions/{java-spring,angular,jsf-legacy,tests}.instructions.md` (path-scopées) + `.claude/rules/*.md` (jumeau) | gym + pépites (vérifié doc) |
| Skills | `.github/skills/` & `.claude/skills/` : `generer-test-junit`, `caracteriser-legacy` | gym + TP5b |
| Agent | `security-reviewer` (`.github/agents/*.agent.md` + `.claude/agents/*.md`), read-only | J3 (testé) |
| Hooks (local) | `.claude/hooks/protect-tests.js` + `protect-bank-rules.js` (node-testés, BOM-safe) | J3 (testés) |
| Prompts | `.github/prompts/*.prompt.md` : tests, refactor-legacy, migration-jsf-angular, doc-auto, code-review (bibliothèque d'équipe) | enrichi |

Copilot-first ; `AGENTS.md`/`SKILL.md` = **standards ouverts** (lus aussi par Claude
Code/Codex). Les hooks locaux **doublent** la CI (rapide en local, ceinture+bretelles).

## 6. La CI GitLab — « la boucle de plus » (le cœur **neuf**)
`.gitlab-ci.yml` à la racine, **MR-first** (`rules: - if: $CI_PIPELINE_SOURCE ==
"merge_request_event"`). Stages séquentiels ; un stage rouge **bloque le merge**
(pipeline requis + règles d'approbation / CODEOWNERS).

**Stages** : `build → test → quality → security`.

- **build** : `mvn -B clean compile` (+ `ng build` côté front, job séparé, cache npm/.m2).
- **test** : `mvn -B test` (JUnit) + `ng test --watch=false` (Jasmine/Jest) ; **JaCoCo**
  publié (`artifacts:reports`) + **gate de couverture** (`coverage:` regex ; MR coverage
  check). Un test rouge **arrête** le pipeline.
- **quality** (= l'anti-connerie maison) :
  - **PIT mutation** : `mvn -B org.pitest:pitest-maven:mutationCoverage` avec
    `mutationThreshold` → **bloque les tests décoratifs** (le faux-vert).
  - **Gates garde-fous IA** (scripts, `exit 1` si motif trouvé — la logique des hooks
    portée en CI, donc valable même quand l'IA pousse sans hook local) :
    - `no-weakened-test` : la **MR ne réduit pas** le nb d'assertions / ne supprime pas
      de `*Test.java` (diff vs base).
    - `no-double-money` : `grep -rE '\b(double|float)\b.*(montant|frais|agios|solde)'`.
    - `no-rib-log` : `grep -riE 'log\.[a-z]+\(.*\b(rib|iban)\b'`.
    - `no-get-optional` : `grep -rE 'findById\([^)]*\)\.get\(\)'`.
- **security** (natif GitLab — pas de bolt-on) :
  - **Secret Detection** (`include: - template: Jobs/Secret-Detection.gitlab-ci.yml`),
    **tourne sur gitleaks** + ruleset GitLab (~200 patterns). **Custom** via
    `.gitlab/secret-detection-ruleset.toml` (passthrough fichier) qui **étend** un
    `gitleaks.toml` → on y **branche la règle IBAN-FR** déjà écrite au gym :
    ```toml
    # .gitlab/secret-detection-ruleset.toml
    [secrets]
      [[secrets.passthrough]]
        type   = "file"
        target = "gitleaks.toml"
        value  = "extended-gitleaks-config.toml"
    ```
    ```toml
    # extended-gitleaks-config.toml
    [extend]
    path = "/gitleaks.toml"
    [[rules]]
      id = "iban-fr-en-clair"
      description = "IBAN francais en clair"
      regex = '''FR\d{2}(?:\s?\d{4}){5}\s?\d{3}'''
    ```
  - **SAST** (`Jobs/SAST.gitlab-ci.yml`) — SpotBugs/Semgrep natif (SQLi, etc.).
  - **Dependency Scanning** — deps douteuses / slopsquatting.

> *À finaliser sur la doc GitLab au moment du build :* la forme exacte du gate de
> couverture bloquant (Coverage check approval rule = Ultimate ; sinon seuil vérifié par
> script), et le wiring `merge request pipelines` + `merge when pipeline succeeds`.

## 7. Stratégie de vérification — **honnête** (règle #1 : vérifier avant de livrer)
- **Ce repo n'est NI compilé NI testé dans l'environnement de préparation** (pas de
  Maven ; la CI tourne sur **GitLab**, pas ici). **Le premier pipeline GitLab EST la
  vérification.** L'agent livre du code **« non vérifié localement »** — c'est **assumé
  et écrit ici**, pas découvert plus tard.
- **Mitigations** :
  1. **Walking skeleton d'abord** : le plus fin vertical qui fait passer **tous** les
     gates au vert — on prouve **la boucle** avant toute largeur métier.
  2. **Valeurs métier prouvées par harnais Java standalone** (`javac`/`java`, dispo)
     quand c'est de la logique pure — technique éprouvée cette semaine (TP1/2/4/5b).
  3. **1 commit = 1 pipeline** ; on lit le 1er pipeline rouge et on corrige.
- **Aucune affirmation « tests verts » sans le pipeline.** Les docs disent « à valider
  au 1er pipeline », jamais « ça marche ».

## 8. Référence vs legacy (cadrage **dur** — anti-confusion)
- **~95 % du repo = la route pavée** : structure, conventions, garde-fous, CI — **à
  copier**.
- **1 zone legacy étiquetée** (`legacy-jsf/README.md` : « ⚠ legacy **à taming** — ne pas
  imiter ; sert d'exercice de compréhension + cible de migration ») avec **2-3 dettes
  contenues**. La CI **les attrape** (démontre la valeur des gates). **Jamais d'ambiguïté**
  « fais comme ça » vs « voilà ce qu'on dompte ».

## 9. Naming / neutralisation
Identifiants techniques **sans nom de banque** (règle gym : `poc-ca-titres` → `poc-titres`),
labels métier FR autorisés. Package `fr.formation.titres` (neutre). Pour un usage
portfolio public : passer `preparer-push-public` (audit nom banque). GitLab interne CA :
le nom métier peut rester.

## 10. Hors scope (YAGNI — anti-ERREUR #2)
Pas de LLM runtime · pas de microservices/k8s · pas d'auth complexe (stub) · pas de
largeur métier (DAT/mobilité/plus d'écrans) **avant** que la boucle CI soit verte · pas
de doc encyclopédique : la spec et le plan visent **le pipeline vert**, pas le volume.

## 11. Livrables (ordre)
1. Cette **spec** (validée).
2. Le **plan ultra-détaillé** (`docs/PLAN.md`) — étapes atomiques, chacune = un commit /
   un pipeline, walking skeleton d'abord.
3. Le **repo** (sur GO) : skeleton + garde-fous + CI, puis profondeur métier, puis legacy.
