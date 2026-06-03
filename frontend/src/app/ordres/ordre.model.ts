// Contrat partagé avec le backend (fr.formation.titres.ordres). Tout est typé :
// pas de `any`. Les montants sont des `number` ici — pour AFFICHER seulement ;
// les calculs d'argent restent côté backend (BigDecimal), jamais en float JS.

export type StatutOrdre = 'RECU' | 'EXECUTE' | 'BLOQUE';

export interface OrdreBourse {
  id: number;
  codeClient: string;
  quantite: number;
  coursLimite: number;
  statut: StatutOrdre;
  fraisPercus: number;
  agiosPercus: number;
  dateCreation: string;
  dateExecution: string | null;
}

export interface CreerOrdreRequest {
  codeClient: string;
  quantite: number;
  coursLimite: number;
}
