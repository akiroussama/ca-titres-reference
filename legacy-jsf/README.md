# ⚠ Legacy JSF — à dompter (PAS la route pavée)

Ce dossier est le **musée des anti-patterns** : du JSF 2.x (`javax.faces`)
représentatif de l'existant CA Titres, **avant** migration. Il est ici
**volontairement** :

- **hors de la route pavée** (`backend/`) : il n'est pas compilé par le
  pipeline et ne sert pas de modèle ;
- **hors du scope des garde-fous** : `ci/gate-ai-guardrails.sh` scanne
  `backend/src/main/java`, donc ces dettes ne font **pas** rougir le
  pipeline.

Pourquoi ne pas le « gater » comme le reste ? Parce qu'on **ne réécrit
pas tout d'un coup**. Le legacy est toléré et **migré par tranches** vers
`backend/` (Spring) + un front Angular. Les garde-fous protègent le code
**neuf** — ce que l'IA génère aujourd'hui — pas cette dette héritée.

## Les dettes contenues ici (volontaires)

| Dette | Où | Route pavée (à viser) |
|---|---|---|
| Argent en `double` | `Dossier.solde`, `DossierBean.solde` | `BigDecimal` (HALF_UP) |
| Accès direct à l'`Optional` | `DossierBean.charger()` | `orElseThrow` |
| Injection par champ (`@EJB`) | `DossierBean.service` | injection par constructeur |
| IBAN journalisé en clair | `DossierBean.charger()` | masquer / ne pas logger |

Ces dettes correspondent **une à une** aux contrôles de
`ci/gate-ai-guardrails.sh`. Lancé **sur ce dossier**, le gate
**rougirait** :

```bash
bash ci/gate-ai-guardrails.sh legacy-jsf   # -> ROUGE (les dettes sont vues)
bash ci/gate-ai-guardrails.sh              # -> VERT  (scope backend, legacy ignoré)
```

C'est la preuve que le gate **sait** les voir ; il ne les voit pas ici
car le legacy est **hors scope, par décision, pas par oubli**.

> Note : la Secret Detection / le SAST natifs GitLab scannent, eux, tout
> le dépôt. Les éventuelles trouvailles sur ce legacy remontent au
> **tableau de bord sécurité** (visibles, non bloquantes) — la dette est
> **éclairée**, jamais cachée.

## Migration (cible)

`DossierBean` (UI + métier mélangés) se scinde en : entité JPA + service
Spring testé et gaté (`backend/`), + composant Angular qui consomme
l'API. Point de départ : `.github/prompts/refactor-legacy.prompt.md`.
