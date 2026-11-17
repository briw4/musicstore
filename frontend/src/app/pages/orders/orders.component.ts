import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { Subject, catchError, map, of, startWith, switchMap } from 'rxjs';
import { OrdersService } from '../../core/orders.service';
import { Order, orderStatus } from '../../core/order.models';
import { apiError } from '../../core/api-error';

interface HistoryState { orders?: Order[]; error?: string; loading: boolean; }

@Component({
  selector: 'app-orders', imports: [CurrencyPipe, DatePipe, RouterLink, MatButtonModule],
  styleUrl: './orders.scss',
  template: `
    <h1>Mes commandes</h1><p class="orders-intro">Retrouvez vos achats et leur état d'avancement.</p>
    @if (state(); as state) {
      @if (state.loading) { <p class="notice" role="status">Chargement de vos commandes…</p> }
      @else if (state.error) { <div class="notice surface" role="alert"><p>{{ state.error }}</p>
        <button mat-flat-button (click)="refresh.next()">Réessayer</button></div> }
      @else if (state.orders?.length) {
        <div class="order-list">
          @for (order of state.orders; track order.id) {
            <article class="order-row surface">
              <div><h2>Commande #{{ order.id }}</h2><p>{{ order.dateCommande | date:'d MMMM y, HH:mm':undefined:'fr' }}</p></div>
              <span class="order-status">{{ statuses[order.statut] }}</span>
              <strong>{{ order.montant | currency:'EUR':'symbol':'1.2-2':'fr' }}</strong>
              <a mat-stroked-button [routerLink]="['/commandes', order.id]">Voir la commande</a>
            </article>
          }
        </div>
      } @else { <section class="notice surface"><h2>Vous n'avez pas encore de commande</h2>
        <p>Vos achats apparaîtront ici après validation de votre panier.</p>
        <a mat-flat-button routerLink="/catalogue">Découvrir les instruments</a></section> }
    }
  `,
})
export class OrdersComponent {
  private readonly api = inject(OrdersService);
  protected readonly statuses = orderStatus;
  protected readonly refresh = new Subject<void>();
  protected readonly state = toSignal(this.refresh.pipe(startWith(undefined), switchMap(() => this.api.history().pipe(
    map((orders): HistoryState => ({ orders: [...orders].sort((a, b) => b.id - a.id), loading: false })),
    startWith<HistoryState>({ loading: true }),
    catchError((error: unknown) => of<HistoryState>({ error: apiError(error), loading: false })),
  ))));
}
