import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { Observable } from 'rxjs';
import { CartService } from '../../core/cart.service';
import { Cart } from '../../core/order.models';
import { apiError } from '../../core/api-error';
import { ProductImageComponent } from '../../shared/product-image.component';

@Component({
  selector: 'app-cart', imports: [CurrencyPipe, RouterLink, MatButtonModule, ProductImageComponent],
  templateUrl: './cart.component.html', styleUrl: './cart.component.scss',
})
export class CartComponent {
  protected readonly cart = inject(CartService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly router = inject(Router);
  protected readonly error = signal('');
  protected readonly uncertain = signal(false);
  protected readonly confirming = signal(false);
  constructor() { this.load(); }
  protected load(): void { this.run(this.cart.load()); }
  protected quantity(id: number, quantity: number): void { this.run(this.cart.setQuantity(id, quantity)); }
  protected remove(id: number): void { this.run(this.cart.remove(id)); }
  protected cancelConfirmation(): void { this.confirming.set(false); }
  protected checkout(): void {
    if (this.cart.busy() || !this.cart.cart()?.articles.length) return;
    if (!this.confirming()) { this.confirming.set(true); return; }
    this.error.set(''); this.uncertain.set(false);
    this.cart.checkout().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (order) => void this.router.navigate(['/commandes', order.id], { state: { created: true } }),
      error: (error: unknown) => {
        this.confirming.set(false);
        if (error instanceof HttpErrorResponse && (error.status === 0 || error.status >= 500)) {
          this.uncertain.set(true);
          this.error.set('La confirmation n’a pas été reçue. Vérifiez vos commandes avant de réessayer.');
        } else this.error.set(apiError(error));
      },
    });
  }
  private run(action: Observable<Cart>): void {
    if (this.cart.busy()) return;
    this.confirming.set(false); this.error.set(''); this.uncertain.set(false);
    action.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({ error: (error: unknown) => this.error.set(apiError(error)) });
  }
}
