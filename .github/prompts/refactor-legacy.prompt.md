---
mode: agent
description: Refactore un service legacy SOUS FILET (caractériser d'abord).
---
Refactore `${input:cible}` en **préservant le comportement** :
1. **D'abord** écris des tests de **caractérisation** qui figent le comportement ACTUEL
   (même imparfait) — le filet.
2. Lance les tests (le filet doit être vert).
3. Refactore par **petites étapes** (constantes nommées, extraire les responsabilités,
   requêtes paramétrées) — un **commit vert à chaque étape**.
4. À la fin : les tests de caractérisation restent **verts à l'identique**.
Ne modifie aucun test pour le faire passer.
