import { Component } from '@angular/core';
import { OrdresComponent } from './ordres/ordres.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [OrdresComponent],
  template: `
    <main>
      <h1>CA Titres — référence</h1>
      <app-ordres />
    </main>
  `,
})
export class AppComponent {}
