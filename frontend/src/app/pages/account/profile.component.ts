import { HttpClient } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { Router, RouterLink } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthService } from '../../core/auth.service';
import { ClientProfile } from '../../core/auth.models';
import { apiError } from '../../core/api-error';

@Component({
  selector: 'app-profile', imports: [RouterLink, MatButtonModule], styleUrl: './account.scss',
  template: `
    <section class="account-card surface">
      <h1>Mon compte</h1>
      @if (state(); as state) {
        @if (state.profile; as profile) {
          <p>Bonjour {{ profile.prenom }}, bienvenue dans votre espace.</p>
          <dl class="profile-grid"><div><dt>Nom</dt><dd>{{ profile.prenom }} {{ profile.nom }}</dd></div>
            <div><dt>Email</dt><dd>{{ profile.email }}</dd></div>
            <div><dt>Téléphone</dt><dd>{{ profile.telephone || 'Non renseigné' }}</dd></div></dl>
          <a mat-flat-button routerLink="/catalogue">Découvrir les instruments</a>
        } @else { <p class="form-error" role="alert">{{ state.error }}</p> }
      } @else { <p role="status">Chargement de votre compte…</p> }
      <p><button mat-button (click)="logout()">Se déconnecter</button></p>
    </section>
  `,
})
export class ProfileComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly state = toSignal(inject(HttpClient).get<ClientProfile>(`/api/clients/${this.auth.session()!.clientId}`)
    .pipe(map((profile) => ({ profile, error: '' })),
      catchError((error: unknown) => of({ profile: null, error: apiError(error) }))));
  protected logout(): void { this.auth.clear(); void this.router.navigateByUrl('/catalogue'); }
}
