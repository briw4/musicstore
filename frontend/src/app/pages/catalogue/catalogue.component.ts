import { CurrencyPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatPaginatorModule, MatPaginatorIntl } from '@angular/material/paginator';
import { catchError, combineLatest, map, of, startWith, Subject, switchMap, tap } from 'rxjs';
import { CataloguePage, instrumentTypes, typeLabel } from '../../core/catalogue.models';
import { CatalogueService } from '../../core/catalogue.service';
import { apiError } from '../../core/api-error';
import { ProductImageComponent } from '../../shared/product-image.component';
import { catalogueQuery } from './catalogue-query';
import { frenchPaginator } from './french-paginator';

interface CatalogueState { loading: boolean; page?: CataloguePage; error?: string; }

@Component({
  selector: 'app-catalogue',
  imports: [CurrencyPipe, ReactiveFormsModule, RouterLink, MatButtonModule, MatPaginatorModule, ProductImageComponent],
  providers: [{ provide: MatPaginatorIntl, useFactory: frenchPaginator }],
  templateUrl: './catalogue.component.html',
  styleUrl: './catalogue.component.scss',
})
export class CatalogueComponent {
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(CatalogueService);
  private readonly reload = new Subject<void>();
  protected readonly types = instrumentTypes;
  protected readonly typeLabel = typeLabel;
  protected readonly filters = inject(FormBuilder).nonNullable.group({
    recherche: ['', Validators.maxLength(255)], type: [''],
    maximum: ['', Validators.pattern(/^\d{1,10}(\.\d{1,2})?$/)],
    disponible: [false], ordre: ['nom'],
  });
  protected readonly state = toSignal(combineLatest([this.route.queryParamMap, this.reload.pipe(startWith(undefined))]).pipe(
    map(([params]) => catalogueQuery(params)),
    tap((query) => this.filters.patchValue({
      recherche: query['recherche'] ?? '', type: query['type'] ?? '', maximum: query['maximum'] ?? '',
      disponible: query['disponible'] === 'true',
      ordre: query['tri'] === 'prix' ? `prix-${query['direction'].toLowerCase()}` : 'nom',
    }, { emitEvent: false })),
    switchMap((query) => this.api.search(query).pipe(
      map((page): CatalogueState => ({ loading: false, page })),
      startWith<CatalogueState>({ loading: true }),
      catchError((error: unknown) => of<CatalogueState>({ loading: false, error: apiError(error) })),
    )),
  ), { initialValue: { loading: true } as CatalogueState });

  protected apply(page = 0): void {
    this.filters.markAllAsTouched();
    if (this.filters.invalid) return;
    const filters = this.filters.getRawValue();
    void this.router.navigate([], { relativeTo: this.route, queryParams: {
      recherche: filters.recherche.trim() || null, type: filters.type || null,
      maximum: filters.maximum || null, disponible: filters.disponible || null,
      ordre: filters.ordre === 'nom' ? null : filters.ordre, page: page || null,
    } });
  }

  protected reset(): void {
    this.filters.reset({ recherche: '', type: '', maximum: '', disponible: false, ordre: 'nom' });
    this.apply();
  }

  protected retry(): void { this.reload.next(); }
}
