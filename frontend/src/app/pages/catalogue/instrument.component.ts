import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { Title } from '@angular/platform-browser';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { catchError, map, of, startWith, switchMap, tap } from 'rxjs';
import { Instrument, typeLabel } from '../../core/catalogue.models';
import { CatalogueService } from '../../core/catalogue.service';
import { apiError } from '../../core/api-error';
import { ProductImageComponent } from '../../shared/product-image.component';
import { AddToCartComponent } from '../../shared/add-to-cart.component';

interface InstrumentState { loading: boolean; instrument?: Instrument; error?: string; }

@Component({
  selector: 'app-instrument',
  imports: [CurrencyPipe, RouterLink, MatButtonModule, ProductImageComponent, AddToCartComponent],
  templateUrl: './instrument.component.html',
  styleUrl: './instrument.component.scss',
})
export class InstrumentComponent {
  private readonly api = inject(CatalogueService);
  private readonly title = inject(Title);
  protected readonly typeLabel = typeLabel;
  protected readonly state = toSignal(inject(ActivatedRoute).paramMap.pipe(
    switchMap((params) => {
      const id = Number(params.get('id'));
      if (!Number.isSafeInteger(id) || id <= 0) return of<InstrumentState>({ loading: false, error: 'Cet instrument est introuvable.' });
      return this.api.find(id).pipe(
        tap((instrument) => this.title.setTitle(`${instrument.marque} ${instrument.nom} | Griffon Musique`)),
        map((instrument): InstrumentState => ({ loading: false, instrument })),
        startWith<InstrumentState>({ loading: true }),
        catchError((error: unknown) => of<InstrumentState>({ loading: false,
          error: error instanceof HttpErrorResponse && error.status === 404
            ? 'Cet instrument est introuvable ou a été retiré du catalogue.' : apiError(error) })),
      );
    }),
  ), { initialValue: { loading: true } as InstrumentState });
}
