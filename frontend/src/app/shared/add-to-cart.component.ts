import { Component, DestroyRef, effect, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { AuthService } from '../core/auth.service';
import { CartService } from '../core/cart.service';
import { Instrument } from '../core/catalogue.models';
import { apiError } from '../core/api-error';

@Component({
  selector: 'app-add-to-cart', imports: [ReactiveFormsModule, RouterLink, MatButtonModule],
  template: `
    <div class="purchase">
      <label>Quantité<input type="number" [formControl]="quantity" min="1" [max]="instrument().quantiteStock" step="1"></label>
      <button mat-flat-button [disabled]="cart.busy() || !instrument().quantiteStock" (click)="add()">
        {{ auth.session() ? 'Ajouter au panier' : 'Se connecter pour acheter' }}
      </button>
    </div>
    @if (added()) { <p class="added" role="status">Ajouté au panier. <a routerLink="/panier">Voir mon panier</a></p> }
    @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
  `,
  styles: `.purchase { display: flex; align-items: end; flex-wrap: wrap; gap: 16px; margin: 28px 0 12px; }
    label { width: 80px; } .added { font-size: 12px; line-height: 1.8; color: var(--store-success); }
    .added a { color: var(--store-primary); }`,
})
export class AddToCartComponent {
  readonly instrument = input.required<Instrument>();
  protected readonly auth = inject(AuthService);
  protected readonly cart = inject(CartService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly quantity = new FormControl(1, { nonNullable: true });
  protected readonly added = signal(false);
  protected readonly error = signal('');
  constructor() { effect(() => { this.instrument(); this.quantity.setValue(1); this.added.set(false); this.error.set(''); }); }
  protected add(): void {
    if (this.cart.busy()) return;
    if (!this.auth.session()) {
      void this.router.navigate(['/connexion'], { queryParams: { retour: `/instruments/${this.instrument().id}` } });
      return;
    }
    const quantity = this.quantity.value;
    if (!Number.isSafeInteger(quantity) || quantity < 1 || quantity > this.instrument().quantiteStock) {
      this.error.set('Choisissez une quantité entière dans la limite du stock disponible.'); return;
    }
    this.error.set(''); this.added.set(false);
    this.cart.add(this.instrument().id, quantity).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => this.added.set(true), error: (error: unknown) => this.error.set(apiError(error)),
    });
  }
}
