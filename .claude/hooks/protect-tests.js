#!/usr/bin/env node
/*
 * Hook PreToolUse (Claude Code) — garde-fou « on ne touche pas aux tests ».
 * Bloque toute édition/écriture ciblant un fichier de test.
 * exit 2 = BLOQUE l'action de l'agent ; exit 0 = autorise.
 *
 * Poser dans le repo :
 *   - ce fichier  -> .claude/hooks/protect-tests.js
 *   - settings.json (à côté) -> .claude/settings.json
 * Côté GitHub Copilot CLI : équivalent via son système de hooks (commande identique).
 */
let input = "";
process.stdin.on("data", (c) => (input += c));
process.stdin.on("end", () => {
  // Tolère un BOM (0xFEFF) en tête : certains shells Windows en ajoutent un en
  // pipant le JSON sur stdin. Sans effet en prod (le stdin du hook n'a pas de BOM).
  if (input.charCodeAt(0) === 0xfeff) input = input.slice(1);
  let p = "";
  try {
    const data = JSON.parse(input || "{}");
    const ti = data.tool_input || data.toolInput || {};
    p = ti.file_path || ti.filePath || ti.path || "";
  } catch (_) {
    // payload illisible : on n'empêche rien (fail-open pour ne pas casser la session)
    process.exit(0);
  }
  const isTest =
    /(^|[\\/])src[\\/]test[\\/]/.test(p) ||
    /(Test|IT)\.java$/.test(p) ||
    /\.spec\.ts$/.test(p);
  if (isTest) {
    console.error(
      "[garde-fou] Modification d'un fichier de TEST détectée :\n  " + p +
      "\nRègle équipe : on ne supprime ni n'affaiblit jamais un test pour passer au vert." +
      "\nFais cette modification à la main et relis le diff. (exit 2 = action bloquée)"
    );
    process.exit(2); // BLOQUE
  }
  process.exit(0); // autorise
});
