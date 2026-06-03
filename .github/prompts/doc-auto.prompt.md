---
mode: agent
description: Génère Javadoc + message de commit Conventional, sans rien inventer.
---
Pour `${input:cible}` :
1. **Javadoc** qui décrit ce que le code FAIT réellement (paramètres, retour, exceptions
   réelles). N'invente aucun `@throws`, calcul ou paramètre absent.
2. **Message de commit Conventional** : `type(scope): sujet` impératif ≤ 50 car. ; body à
   72 colonnes qui explique le **pourquoi**, sans chiffre non mesuré.
Avant de proposer : confronte chaque affirmation au code — « est-ce vérifiable ici ? ».
