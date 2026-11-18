import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { catchError, map, of, startWith, switchMap } from 'rxjs';
import { OrdersService } from '../../core/orders.service';
import { Order, orderStatus } from '../../core/order.models';
import { apiError } from '../../core/api-error';
import { ProductImageComponent } from '../../shared/product-image.component';

interface OrderState { order?: Order; error?: string; loading: boolean; }

@Component({
  selector: 'app-order', imports: [CurrencyPipe, DatePipe, RouterLink, MatButtonModule, ProductImageComponent],
  styleUrl: './orders.scss',
  template: `
    <a class="back-link" routerLink="/commandes">Toutes mes commandes</a>
    @if (state(); as state) {
      @if (state.loading) { <p class="notice" role="status">Chargement de la commande…</p> }
      @else if (state.error) { <section class="notice surface" role="alert"><h1>Commande indisponible</h1><p>{{ state.error }}</p></section> }
      @else if (state.order; as order) {
        @if (created) { <div class="confirmation" role="status"><h1>Votre commande est confirmée</h1>
          <p>Merci pour votre achat. Retrouvez les détails ci-dessous et dans votre historique.</p></div> }
        <section class="order-receipt surface">
          <div class="receipt-heading"><div><h2>Commande #{{ order.id }}</h2>
            <p>{{ order.dateCommande | date:'d MMMM y, HH:mm':undefined:'fr' }}</p></div>
            <span class="order-status">{{ statuses[order.statut] }}</span></div>
          @for (line of order.articles; track line.instrumentId) {
            <article class="receipt-line">
              <div class="receipt-photo"><app-product-image [instrument]="line" [compact]="true" /></div>
              <div><span>{{ line.marque }}</span><h3>{{ line.nom }}</h3>
                <p>{{ line.quantite }} × {{ line.prixUnitaire | currency:'EUR':'symbol':'1.2-2':'fr' }}</p></div>
              <strong>{{ line.sousTotal | currency:'EUR':'symbol':'1.2-2':'fr' }}</strong>
            </article>
          }
          <div class="receipt-total"><span>Total de la commande</span><strong>{{ order.montant | currency:'EUR':'symbol':'1.2-2':'fr' }}</strong></div>
          <p class="receipt-note">Les prix indiqués sont ceux enregistrés lors de votre commande.</p>
          <a mat-flat-button routerLink="/catalogue">Continuer mes achats</a>
        </section>
      }
    }
  `,
})
export class OrderComponent {
  private readonly api = inject(OrdersService);
  protected readonly statuses = orderStatus;
  protected readonly created = inject(Router).currentNavigation()?.extras.state?.['created'] === true;
  protected readonly state = toSignal(inject(ActivatedRoute).paramMap.pipe(switchMap((params) => {
    const id = Number(params.get('id'));
    if (!Number.isSafeInteger(id) || id <= 0) return of<OrderState>({ loading: false, error: 'Cette commande est introuvable.' });
    return this.api.find(id).pipe(map((order): OrderState => ({ order, loading: false })),
      startWith<OrderState>({ loading: true }),
      catchError((error: unknown) => of<OrderState>({ loading: false, error: apiError(error) })));
  })));
}
