---
mode: agent
description: Revue de sécurité/correction d'un diff (lecture seule).
---
Relis le diff courant en **lecture seule**. Relis les **tests d'abord** (refuse tout test
affaibli/supprimé). Signale, avec `fichier:ligne` + sévérité, UNIQUEMENT : montant en
`double`, `findById().get()`, SQL concaténé, RIB/IBAN loggé, test affaibli, autorisation
manquante. Pas de remarque de style. Si rien : « RAS sécurité/correction ».
