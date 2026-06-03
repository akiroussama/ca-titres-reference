import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { OrdresService } from './ordres.service';
import { OrdreBourse } from './ordre.model';

/**
 * Liste des ordres d'un client + exécution. Composant standalone ; l'état
 * asynchrone est en signals ; nouveau control flow (@if/@for). Aucune
 * logique d'argent ici : on affiche ce que le backend a calculé.
 */
@Component({
  selector: 'app-ordres',
  standalone: true,
  imports: [FormsModule],
  template: `
    <section class="ordres">
      <h2>Ordres d'un client</h2>

      <form class="recherche" (ngSubmit)="charger()">
        <label for="client">Code client</label>
        <input id="client" name="client" [(ngModel)]="codeClient" placeholder="ex. C1" />
        <button type="submit" [disabled]="!codeClient">Charger</button>
      </form>

      @if (erreur()) {
        <p class="erreur" role="alert">{{ erreur() }}</p>
      }

      @if (chargement()) {
        <p>Chargement…</p>
      } @else if (ordres().length === 0) {
        <p>Aucun ordre à afficher.</p>
      } @else {
        <table>
          <thead>
            <tr>
              <th>Id</th>
              <th>Quantité</th>
              <th>Cours limite</th>
              <th>Statut</th>
              <th>Frais perçus</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            @for (o of ordres(); track o.id) {
              <tr>
                <td>{{ o.id }}</td>
                <td>{{ o.quantite }}</td>
                <td>{{ o.coursLimite }}</td>
                <td>{{ o.statut }}</td>
                <td>{{ o.fraisPercus }}</td>
                <td>
                  <button
                    type="button"
                    [disabled]="o.statut !== 'RECU'"
                    (click)="executer(o)"
                  >
                    Exécuter
                  </button>
                </td>
              </tr>
            }
          </tbody>
        </table>
      }
    </section>
  `,
})
export class OrdresComponent {
  private readonly service = inject(OrdresService);

  codeClient = '';
  readonly ordres = signal<OrdreBourse[]>([]);
  readonly chargement = signal(false);
  readonly erreur = signal<string | null>(null);

  charger(): void {
    const client = this.codeClient.trim();
    if (!client) {
      return;
    }
    this.chargement.set(true);
    this.erreur.set(null);
    this.service.lister(client).subscribe({
      next: (liste) => {
        this.ordres.set(liste);
        this.chargement.set(false);
      },
      error: () => {
        this.erreur.set('Impossible de charger les ordres.');
        this.chargement.set(false);
      },
    });
  }

  executer(ordre: OrdreBourse): void {
    this.service.executer(ordre.id).subscribe({
      next: (maj) =>
        this.ordres.update((liste) => liste.map((o) => (o.id === maj.id ? maj : o))),
      error: () => this.erreur.set("Échec de l'exécution de l'ordre."),
    });
  }
}
