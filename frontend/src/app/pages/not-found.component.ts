import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-not-found',
  imports: [RouterLink, MatButtonModule],
  template: `
    <section class="surface empty-page">
      <h1>Page introuvable</h1>
      <p>Cette adresse ne correspond à aucune page du magasin.</p>
      <a mat-flat-button routerLink="/accueil">Retour à l'accueil</a>
    </section>
  `,
})
export class NotFoundComponent {}
