import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { CataloguePage, Instrument } from './catalogue.models';

@Injectable({ providedIn: 'root' })
export class CatalogueService {
  private readonly http = inject(HttpClient);

  search(filters: Record<string, string>) {
    return this.http.get<CataloguePage>('/api/instruments/catalogue', {
      params: new HttpParams({ fromObject: filters }),
    });
  }

  find(id: number) {
    return this.http.get<Instrument>(`/api/instruments/${id}`);
  }
}
