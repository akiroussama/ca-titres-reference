#!/usr/bin/env bash
# Gate « garde-fous IA » — la logique des hooks portée en CI (vaut même quand l'IA pousse
# sans hook local). exit 1 si un motif interdit est trouvé dans le code de prod backend.
#
# Scope DUR (1er argument, défaut backend/src/main/java) : on ne scanne QUE le code
# applicatif de prod. Allowlist obtenue PAR le scope :
#   - legacy-jsf/ exclu (c'est l'appât étiqueté, pas la route pavée) ;
#   - src/test exclu (les tests citent les patterns) ;
#   - AGENTS.md / *.instructions.md / prompts exclus (ils DÉCRIVENT les interdits).
# Sans ce scope, le pipeline serait rouge dès le 1er jour pour de mauvaises raisons.
set -uo pipefail

SCOPE="${1:-backend/src/main/java}"
fail=0
flag() { echo ">>> GATE ROUGE — $1"; fail=1; }

if [ ! -d "$SCOPE" ]; then
  echo "Scope introuvable : $SCOPE (rien à scanner)."
  exit 0
fi

# 1. Montant en double/float (l'argent = BigDecimal).
if grep -rEn '\b(double|float)\b[^;=]{0,40}\b(montant|frais|agios|solde|prix|taux|cumul)' "$SCOPE"; then
  flag "montant en double/float — utiliser BigDecimal"
fi

# 2. RIB/IBAN loggé en clair (donnée sensible).
if grep -rEin 'log\.[a-z]+\([^;]{0,200}\b(rib|iban)\b' "$SCOPE"; then
  flag "RIB/IBAN loggé en clair — masquer ou retirer"
fi

# 3. findById(...).get() — utiliser orElseThrow.
if grep -rEn 'findById\([^)]*\)\.get\(\)' "$SCOPE"; then
  flag "findById(...).get() — utiliser orElseThrow"
fi

if [ "$fail" -ne 0 ]; then
  echo ""
  echo "Au moins un garde-fou a sauté. La route pavée n'accepte pas ces patterns."
  echo "(Le code legacy étiqueté est hors-scope : il vit dans legacy-jsf/, pas dans $SCOPE.)"
  exit 1
fi
echo "OK — aucun motif interdit dans $SCOPE."
