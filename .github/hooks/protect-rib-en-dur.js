#!/usr/bin/env node
// >>> Artefact formateur — hook preToolUse « RIB en dur » pour GitHub Copilot CLI.
//
// BUT : empêcher un agent IA d'ÉCRIRE un RIB (ou un IBAN FR) en dur dans le
// code — Java, TypeScript, SQL, properties, n'importe quel fichier. C'est plus
// large que protect-bank-rules.js (qui ne bloque qu'un RIB/IBAN *loggé*) : ici
// on refuse le littéral n'importe où dans le texte écrit.
//
// CIBLE : GitHub Copilot CLI. La config de hooks Copilot accepte la structure
// Claude Code (matcher/hooks imbriqués, champ `type`, event preToolUse OU
// PreToolUse). Voir .github/hooks/hooks.config.json + README de ce dossier.
//
// MÉCANISME DE BLOCAGE (le fiable) : exit 2 + raison sur stderr. C'est la voie
// commune Claude/VS Code/CLI (les configs fonctionnent « sans modification »).
// On émet EN PLUS un JSON { "permissionDecision": "deny" } sur stdout : couche
// Copilot-native additive. Le hook bloque même si ce JSON est ignoré.
//
// DÉTERMINISTE : regex sur le texte écrit, sans réseau ni Maven. Indépendant de
// la forme de l'outil (Write/content, Edit/new_string, MultiEdit/edits[]).
// FAIL-OPEN : payload illisible => exit 0 (on ne casse pas la session).
//
// PÉRIMÈTRE (assumé, voir README) : couvre le RIB FR (23 car., groupes espacés
// ou collés) et l'IBAN FR (27 car., avec/sans espaces). Hors périmètre connu :
// RIB séparés par tirets/points et IBAN non-FR — on préfère un trou documenté à
// une regex trop large qui ferait des faux positifs (et finirait désactivée).

let raw = "";
process.stdin.on("data", (c) => (raw += c));
process.stdin.on("end", () => {
  // Tolère un BOM (0xFEFF) en tête (certains shells Windows en ajoutent un).
  if (raw.charCodeAt(0) === 0xfeff) raw = raw.slice(1);
  let input;
  try {
    input = JSON.parse(raw || "{}");
  } catch (_) {
    process.exit(0); // illisible -> fail-open
  }
  const ti = input.tool_input || input.toolInput || input.arguments || {};

  // Reconstituer le TEXTE réellement introduit, quelle que soit la forme :
  //   Write     -> content        Edit -> new_string
  //   MultiEdit -> edits[].new_string
  const parts = [];
  if (typeof ti.content === "string") parts.push(ti.content);
  if (typeof ti.new_string === "string") parts.push(ti.new_string);
  if (typeof ti.text === "string") parts.push(ti.text);
  if (Array.isArray(ti.edits)) {
    for (const e of ti.edits) {
      if (e && typeof e.new_string === "string") parts.push(e.new_string);
    }
  }
  const texte = parts.join("\n");
  if (!texte) process.exit(0); // rien d'inspectable (Read, Bash, ls...)

  // --- Détection ---------------------------------------------------------
  // IBAN FR : FR + 2 chiffres + 23 car. (BBAN), en groupes de 4 ou collés.
  const ibanFr =
    /\bFR\d{2}(?:[ ]?[0-9A-Z]{4}){5}[ ]?[0-9A-Z]{3}\b/i;
  // RIB FR : banque(5) + guichet(5) + compte(11 alphanum) + clé(2), espaces
  // simples optionnels entre les groupes.
  const ribFr =
    /\b\d{5}[ ]?\d{5}[ ]?[0-9A-Za-z]{11}[ ]?\d{2}\b/;

  const hit = (texte.match(ibanFr) && "IBAN FR") || (ribFr.test(texte) && "RIB");
  if (hit) {
    const m = (texte.match(ibanFr) || texte.match(ribFr))[0];
    const masque = m.replace(/[ ]/g, "").slice(0, 4) + "****"; // ne pas relog le RIB en clair
    const raison =
      "[règle bancaire] " + hit + " en dur détecté (" + masque +
      ") — un identifiant bancaire ne doit JAMAIS être codé en dur (donnée " +
      "sensible, AGENTS.md). Externaliser en configuration/secret, ou utiliser " +
      "une valeur fictive de test documentée. Édition bloquée.";
    // Couche Copilot-native (additive) : ignoree par les outils qui ne la lisent pas.
    process.stdout.write(
      JSON.stringify({ permissionDecision: "deny", additionalContext: raison })
    );
    // Bloqueur fiable, cross-tool : exit 2 + raison sur stderr.
    console.error(raison);
    process.exit(2);
  }
  process.exit(0); // RAS
});
