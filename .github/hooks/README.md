# Hooks Copilot CLI — `protect-rib-en-dur`

Empêche un agent IA (GitHub Copilot CLI) d'**écrire un RIB ou un IBAN FR en dur**
dans le code (Java, TypeScript, SQL, `.properties`… n'importe quel fichier).

Un hook = **deux morceaux** :

| Morceau | Fichier | Rôle |
|---|---|---|
| La déclaration (JSON) | `hooks.config.json` | dit « avant chaque écriture, lance cette commande » |
| L'action (script) | `protect-rib-en-dur.js` | analyse le texte écrit et **bloque** si un RIB/IBAN est détecté |

Le JSON ne fait pas le travail : il **branche** le script. (Même principe que côté
Claude Code : `.claude/settings.json` + `.claude/hooks/*.js`.)

## Installer (Copilot CLI)

La config de hooks Copilot CLI accepte la **structure Claude Code** (matcher/hooks
imbriqués, champ `type`, event `preToolUse` **ou** `PreToolUse`). Copier le bloc
`hooks` de `hooks.config.json` dans le **fichier de configuration Copilot CLI**
(celui qui porte déjà `mcpServers` / `lspServers`), au niveau dépôt ou utilisateur.

Le script est invoqué par `node .github/hooks/protect-rib-en-dur.js` (chemin relatif
à la racine du dépôt). Si Copilot exécute le hook depuis un autre répertoire, mettre
un chemin absolu.

> Le format de config exact peut varier selon la version de Copilot CLI : vérifier
> dans la doc/CHANGELOG de votre version. La structure ci-dessus est celle déclarée
> compatible Claude Code (et donc cross-tool).

## Comment ça bloque

- **Mécanisme fiable, cross-tool** : le script sort en **`exit 2`** avec la raison sur
  `stderr` — la voie commune Claude Code / VS Code / Copilot CLI.
- **Couche Copilot additive** : il émet aussi `{"permissionDecision":"deny", …}` sur
  `stdout`. Si cette couche est ignorée, le `exit 2` bloque quand même.
- **Fail-open** : payload illisible → `exit 0` (on ne casse pas la session).
- **Garde** : si l'outil n'écrit pas de texte (Read, Bash…), `exit 0` immédiat — d'où
  un `matcher` volontairement large, filtré par le script.

## Tester (sans Copilot, en node)

```bash
# doit BLOQUER (exit 2)
printf '%s' '{"tool_input":{"content":"String rib=\"30002005500000157841Z25\";"}}' \
  | node .github/hooks/protect-rib-en-dur.js; echo "exit=$?"

# doit PASSER (exit 0)
printf '%s' '{"tool_input":{"content":"card=\"4242424242424242\";"}}' \
  | node .github/hooks/protect-rib-en-dur.js; echo "exit=$?"
```

Corpus validé : RIB collé / espacé, IBAN FR avec/sans espaces, via Write / Edit /
MultiEdit → **exit 2**. Carte 16 chiffres, compteur 20 chiffres, SHA git, UUID,
téléphone, timestamp, code propre, payload illisible → **exit 0**.

## Périmètre (assumé)

- **Couvre** : RIB FR (23 car., groupes espacés ou collés) et IBAN FR (27 car.,
  avec/sans espaces).
- **Trou connu** (volontaire) : RIB séparés par tirets/points et IBAN **non-FR**.
  On préfère un trou documenté à une regex trop large qui ferait des faux positifs —
  un hook qui crie pour rien finit désactivé.
- Un littéral de **23 chiffres exactement** est traité comme un RIB (forme contiguë) :
  rare en code, et suspect par nature.

## Défense en profondeur

Le même geste existe déjà côté serveur (Secret Detection + règle IBAN-FR en CI) et
côté Claude (`.claude/hooks/protect-bank-rules.js`, qui bloque un RIB/IBAN *loggé*).
Ce hook ajoute l'**interdiction du littéral en dur, à l'écriture**, côté Copilot.
Le script peut aussi servir de hook `pre-commit` (même `exit 2`).
