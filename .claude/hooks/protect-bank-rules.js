#!/usr/bin/env node
// >>> Artefact formateur — hook PreToolUse « règles bancaires » (brique T3.5).
// Étend protect-tests.js : bloque, AVANT que ça touche le disque, deux dettes
// critiques que la convention AGENTS.md interdit explicitement :
//   1. un montant déclaré en `double`/`float` (l'argent doit être un BigDecimal) ;
//   2. un RIB/IBAN loggé en clair (donnée sensible).
//
// Déterministe (regex sur le texte écrit), sans Maven, et — point important —
// indépendant de la FORME de l'outil : il inspecte le contenu d'un `Write`
// (content), d'un `Edit` (new_string) ET d'un `MultiEdit` (chaque new_string).
// Un garde-fou qui ne lirait que `content` laisserait passer toutes les
// éditions — pire qu'aucun garde-fou (fausse sécurité).
//
// Fail-open : payload illisible => exit 0 (on ne casse pas la session).
// Blocage = exit 2 + raison sur stderr (renvoyée au modèle). À poser en
// .claude/hooks/protect-bank-rules.js et à déclarer dans .claude/settings.json
// À CÔTÉ de protect-tests.js : deux hooks sur le même event, le plus
// restrictif l'emporte (ils ne se court-circuitent pas).

let raw = "";
process.stdin.on("data", (c) => (raw += c));
process.stdin.on("end", () => {
  // Tolère un BOM (0xFEFF) en tête (certains shells Windows en ajoutent un en
  // pipant le JSON) — sans effet en prod (le stdin du hook n'a pas de BOM).
  if (raw.charCodeAt(0) === 0xfeff) raw = raw.slice(1);
  let input;
  try {
    input = JSON.parse(raw || "{}");
  } catch (_) {
    process.exit(0); // illisible -> fail-open
  }
  const ti = input.tool_input || input.toolInput || {};

  // Reconstituer le TEXTE réellement introduit, quelle que soit la forme :
  //   Write     -> content
  //   Edit      -> new_string
  //   MultiEdit -> concaténation des edits[].new_string
  const parts = [];
  if (typeof ti.content === "string") parts.push(ti.content);
  if (typeof ti.new_string === "string") parts.push(ti.new_string);
  if (Array.isArray(ti.edits)) {
    for (const e of ti.edits) {
      if (e && typeof e.new_string === "string") parts.push(e.new_string);
    }
  }
  const texte = parts.join("\n");
  if (!texte) process.exit(0); // rien d'inspectable (ex. Read, Bash...)

  // Règle 1 : un montant en double/float (l'argent = BigDecimal).
  const doubleMontant =
    /\b(double|float)\b[^;\n=]{0,40}\b(montant|prix|frais|agios|solde|taux|penalit|cumul|commission)/i;
  // Règle 2 : un RIB/IBAN dans un appel de log (donnée sensible en clair).
  const ribLogge =
    /\blog\s*\.\s*(info|debug|warn|error|trace)\b[^;\n]{0,200}\b(rib|iban)\b/i;

  if (doubleMontant.test(texte)) {
    console.error(
      "[règle bancaire] Montant en `double`/`float` détecté — l'argent doit être " +
        "un `BigDecimal` (AGENTS.md, section « Conventions »). Édition bloquée."
    );
    process.exit(2);
  }
  if (ribLogge.test(texte)) {
    console.error(
      "[règle bancaire] RIB/IBAN loggé en clair détecté — donnée sensible " +
        "interdite en log (AGENTS.md). Masquer (ex. `****0144`) ou retirer. " +
        "Édition bloquée."
    );
    process.exit(2);
  }
  process.exit(0);
});
