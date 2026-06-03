#!/usr/bin/env node
// HOOK MINIMAL pour COMPRENDRE le mécanisme (pas pour la prod).
// Règle bidon : refuse toute écriture qui contient le mot « TODO ».
// 3 idées à retenir :
//   1. le hook reçoit le payload de l'outil en JSON sur stdin ;
//   2. exit 2  => l'écriture est BLOQUÉE (le message stderr explique pourquoi) ;
//   3. exit 0  => l'écriture est AUTORISÉE.

let raw = "";
process.stdin.on("data", (c) => (raw += c));
process.stdin.on("end", () => {
  const ti = JSON.parse(raw || "{}").tool_input || {};
  const texte = ti.content || ti.new_string || "";

  if (texte.includes("TODO")) {
    console.error("[hook] Le mot « TODO » est interdit. Écriture bloquée.");
    process.exit(2); // BLOQUE
  }
  process.exit(0); // AUTORISE
});
