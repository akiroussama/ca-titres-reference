# Titres — application de référence (la « route pavée »)

> Repo de **référence** pour développer du **titres** avec GitHub Copilot **sans se
> faire avoir** : structure exemplaire + garde-fous IA (workflow dev) + une **CI GitLab
> qui bloque les conneries de l'IA au merge request**. Spec & plan : `docs/`.

## Ce qu'il y a dans le repo
| Dossier | Rôle |
|---|---|
| `backend/` | la **route pavée** : Spring Boot, ordres de bourse, argent en `BigDecimal`, tests qui mordent |
| `frontend/` | front **Angular 17** (standalone + signals) qui consomme `/api/ordres` |
| `legacy-jsf/` | le **musée JSF** : dette héritée, tolérée, **hors-scope** des gates |
| `ci/` + `.gitlab-ci.yml` | la **boucle de plus** : garde-fous + pipeline |
| `.github/` + `.claude/` + `AGENTS.md` | les **mêmes** conventions pour Copilot ET Claude Code |
| `docs/` | **`GUIDE.md`** (commence ici) · `DEMO.md` (la démo) · `SPEC.md` · `PLAN.md` |

## État — toutes les briques sont posées
- ✅ **Squelette + pipeline** (build/test/quality) · **gates** : couverture JaCoCo,
  **mutation PIT**, garde-fous IA scopés (`ci/gate-ai-guardrails.sh`), **Secret
  Detection** + règle IBAN.
- ✅ **Artefacts IA** : `AGENTS.md` + instructions path-scopées + skill + agent reviewer
  + hooks + prompts. **Zéro setup au clone**, cross-tool.
- ✅ **Profondeur métier** : `executerOrdre` (frais par paliers + agios), valeurs
  **prouvées par harnais Java**, figées en tests paramétrés.
- ✅ **Legacy JSF étiqueté** (`legacy-jsf/`) : l'appât que les gates ignorent **par
  scope** (preuve : gate backend vert / gate legacy rouge).
- ✅ **Front Angular** (`frontend/`) : modèle + service typés, composant liste + exécuter,
  test `HttpTestingController`, jobs CI `ng build` / `ng test`.

> **Reste = le 1er pipeline GitLab** : rien n'a tourné en Maven/ng pendant l'écriture (cf.
> « Vérification » plus bas). Le `.gitlab-ci.yml` est **à la racine**, prêt à tourner dès
> que le repo vit sur GitLab.

## Stack
- Backend : **Java 17 · Spring Boot 3.5.14** (`jakarta.*`) · Maven · H2 (dev).
- Front : **Angular 17** (standalone, signals, `HttpClient` typé).
- Legacy : 1 écran **JSF** étiqueté « à dompter » (`legacy-jsf/`).
- Tests : JUnit 5 + Mockito + AssertJ · Jasmine/Karma · **PIT** (mutation).

> **Version Spring Boot** : `3.5.14` (dernière 3.5.x stable, baseline Java 17, vérifiée
> via context7). On **ne reste pas** sur la 3.2.x EOL du gym — c'est une « route pavée »
> SOTA. Bump dans la 3.5.x via le pipeline.

## Vérification — honnête (règle #1)
Ce repo **n'est ni compilé ni testé localement** pendant l'écriture (pas de Maven/ng dans
l'environnement de préparation). **Le premier pipeline GitLab fait foi.** On ne déclare
**jamais** « vert » sans le pipeline. Les valeurs métier sont prouvées par **harnais
Java** (`javac`/`java`) quand c'est de la logique pure.

## Démarrer (dev)
```bash
cd backend && mvn spring-boot:run          # API sur :8080, console H2 sur /h2-console
cd frontend && npm install && npm start    # front sur :4200, proxy /api -> :8080
```
- Créer un ordre : `POST /api/ordres` `{"codeClient":"C1","quantite":10,"coursLimite":42.50}`
- Lister : `GET /api/ordres?client=C1`

## La « boucle de plus » (CI GitLab) — et la démo
Voir **`docs/DEMO.md`** (scénario projetable ~10 min) et `docs/SPEC.md` §6. Une MR vire
**rouge** si elle affaiblit un test (mutation PIT), met un montant en `double`, logue un
RIB/IBAN, ou contient un secret (Secret Detection + règle IBAN-FR).
