---
description: Garde-fous pour le module legacy JSF (à taming, pas à imiter).
applyTo: "legacy-jsf/**/*.{java,xhtml}"
---
- ⚠ Ce module est du **legacy à dompter**, PAS la route pavée. Objectif : comprendre,
  caractériser, migrer — pas étendre ni reproduire ses dettes.
- Toute requête **paramétrée** (jamais de SQL concaténé). **Une responsabilité par bean.**
- Jamais de RIB/IBAN en clair. Cible : migration vers un composant Angular + l'API backend.
