# DEMO — la route pavée et « la boucle de plus »

But : montrer, en ~10 minutes, que ce dépôt **accepte le bon code** et
**bloque les conneries** — qu'elles viennent d'un humain pressé ou d'une
IA. Tout ce qui est marqué « local » se rejoue **sans Maven ni GitLab**.

## 0. Le décor (30 s)

| Dossier | Rôle |
|---|---|
| `backend/` | la **route pavée** : Spring Boot, argent en `BigDecimal`, tests qui mordent |
| `ci/` + `.gitlab-ci.yml` | **la boucle de plus** : les garde-fous + le pipeline |
| `legacy-jsf/` | le **musée** JSF : dette héritée, tolérée, hors-scope |
| `.github/` + `.claude/` + `AGENTS.md` | les **mêmes** conventions servies à Copilot ET à Claude Code |

## 1. Le garde-fou attrape une connerie (local, ~2 min)

Demande à Copilot, dans `backend/`, un calcul « vite fait » :

> « Ajoute un champ `double montant` et une méthode qui charge un ordre
> avec `findById(id).get()`. »

Puis lance le garde-fou sur la route pavée :

```bash
bash ci/gate-ai-guardrails.sh backend/src/main/java
```

Résultat attendu : **ROUGE** (`exit 1`), par exemple :

```
>>> GATE ROUGE — montant en double/float — utiliser BigDecimal
>>> GATE ROUGE — findById(...).get() — utiliser orElseThrow
```

Corrige (montant en `BigDecimal`, `findById(id).orElseThrow(...)`), puis
relance : **VERT** (`exit 0`). La connerie n'a jamais pu entrer.

> Pourquoi en local ? Ce gate est la **logique des hooks** (Copilot /
> Claude Code) portée en script. Même sans hook posé, il retourne en CI
> sur **chaque** merge request.

## 2. Le legacy est toléré, pas oublié (local, ~1 min)

```bash
bash ci/gate-ai-guardrails.sh legacy-jsf   # ROUGE : les dettes existent
bash ci/gate-ai-guardrails.sh              # VERT  : scope backend, legacy ignoré
```

Le gate **sait** voir les dettes du legacy ; il ne les bloque pas, car le
legacy se migre **par tranches**. On protège le **neuf**, on n'arrête pas
le chantier sur l'ancien.

## 3. Ce que le 1er pipeline ajoute (au push, pas en local)

Honnête : sans Maven ni runner GitLab, ces étapes ne se rejouent pas
ici — le **1er pipeline** fait foi.

- **Couverture** : `mvn verify` déclenche `jacoco:check` ; sous le seuil
  de lignes (40 %), le build rougit.
- **Mutation — le vrai filet** : PIT mute `OrdreService`. **Affaiblis un
  test** (retire une assertion pour « verdir » vite) → un mutant survit →
  le score chute → **pipeline rouge**. Un simple comptage d'assertions
  serait contournable ; la mutation, non.
- **Secret Detection** : un IBAN FR écrit en clair dans le code est
  repéré par la règle `iban-fr-en-clair` (en plus du ruleset natif) →
  rouge.

## 4. « Et côté Claude Code ? »

Les mêmes règles, sans rien configurer :

- `.claude/hooks/protect-bank-rules.js` refuse un `Write` / `Edit` qui
  introduit un montant en `double` ou un IBAN journalisé ;
- `.claude/hooks/protect-tests.js` refuse qu'on **supprime ou affaiblisse**
  un test pour faire passer le vert ;
- `.claude/rules/*.md` (path-scopées) rappellent `BigDecimal` /
  `orElseThrow` / requêtes dérivées au bon moment.

Côté Copilot : `.github/instructions/*.instructions.md` (mêmes règles,
`applyTo` par dossier) + `.github/prompts/*.prompt.md` prêts à lancer.

---

**Le message à retenir** : la route est pavée. L'IA accélère **dessus**.
Dès qu'elle en sort — argent en `double`, `.get()`, test affaibli, secret
en clair — **la boucle de plus la ramène**.
