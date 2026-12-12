import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, computed, effect, inject, signal } from '@angular/core';
import { Observable, catchError, defer, finalize, of, switchMap, tap, throwError } from 'rxjs';
import { AuthService } from './auth.service';
import { Cart, Order } from './order.models';

@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);
  private readonly current = signal<Cart | null>(null);
  readonly cart = this.current.asReadonly();
  readonly busy = signal(false);
  readonly count = computed(() => this.current()?.articles.reduce((sum, item) => sum + item.quantite, 0) ?? 0);

  constructor() {
    effect(() => { const clientId = this.auth.session()?.clientId;
      if (this.current()?.clientId !== clientId) this.current.set(null); });
  }

  load() { return this.perform((cart) => this.http.get<Cart>(`/api/paniers/${cart.id}`).pipe(
    catchError((error: unknown) => {
      if (!(error instanceof HttpErrorResponse) || error.status !== 404) return throwError(() => error);
      this.current.set(null);
      sessionStorage.removeItem(`musicstore.cart.${cart.clientId}`);
      return this.ensure(cart.clientId);
    }),
  )); }
  add(instrumentId: number, quantite: number) {
    return this.perform((cart) => this.http.post<Cart>(`/api/paniers/${cart.id}/instruments`, { instrumentId, quantite }));
  }
  setQuantity(instrumentId: number, quantite: number) {
    return this.perform((cart) => this.http.put<Cart>(`/api/paniers/${cart.id}/instruments/${instrumentId}`, { quantite }));
  }
  remove(instrumentId: number) {
    return this.perform((cart) => this.http.delete<Cart>(`/api/paniers/${cart.id}/instruments/${instrumentId}`));
  }
  checkout() {
    return this.perform((cart) => this.http.post<Order>('/api/commandes', { panierId: cart.id }).pipe(
      tap(() => { if (this.auth.session()?.clientId === cart.clientId) this.current.set({ ...cart, articles: [], montantTotal: 0 }); }),
    ), false);
  }

  private ensure(clientId: number): Observable<Cart> {
    const current = this.current();
    if (current?.clientId === clientId) return of(current);
    const create = () => this.http.post<Cart>('/api/paniers', { clientId });
    const storedId = Number(sessionStorage.getItem(`musicstore.cart.${clientId}`));
    const source = Number.isSafeInteger(storedId) && storedId > 0
      ? this.http.get<Cart>(`/api/paniers/${storedId}`).pipe(catchError((error: unknown) =>
        error instanceof HttpErrorResponse && (error.status === 404 || error.status === 403)
          ? create() : throwError(() => error))) : create();
    return source.pipe(tap((cart) => {
      if (this.auth.session()?.clientId !== clientId) throw new Error('Session changed');
      this.current.set(cart);
      sessionStorage.setItem(`musicstore.cart.${clientId}`, String(cart.id));
    }));
  }

  private perform<T extends Cart | Order>(action: (cart: Cart) => Observable<T>, isCart = true): Observable<T> {
    return defer(() => {
      const clientId = this.auth.session()?.clientId;
      if (!clientId || this.busy()) return throwError(() => new Error('Cart unavailable'));
      this.busy.set(true);
      return this.ensure(clientId).pipe(switchMap(action), tap((result) => {
        if (this.auth.session()?.clientId !== clientId) throw new Error('Session changed');
        if (isCart) this.current.set(result as Cart);
      }), finalize(() => this.busy.set(false)));
    });
  }
}
