import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { CreerOrdreRequest, OrdreBourse } from './ordre.model';

/**
 * Accès à l'API ordres, typé de bout en bout (jamais `any`). L'URL est
 * relative (/api/...) et passe par le proxy en dev : pas d'hôte en dur.
 * Les montants sont calculés côté backend (BigDecimal) ; ici on les affiche.
 */
@Injectable({ providedIn: 'root' })
export class OrdresService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/ordres';

  lister(codeClient: string): Observable<OrdreBourse[]> {
    return this.http.get<OrdreBourse[]>(this.baseUrl, {
      params: { client: codeClient },
    });
  }

  creer(req: CreerOrdreRequest): Observable<OrdreBourse> {
    return this.http.post<OrdreBourse>(this.baseUrl, req);
  }

  executer(id: number): Observable<OrdreBourse> {
    return this.http.post<OrdreBourse>(`${this.baseUrl}/${id}/executer`, {});
  }
}
