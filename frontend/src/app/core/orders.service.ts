import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { AuthService } from './auth.service';
import { Order } from './order.models';

@Injectable({ providedIn: 'root' })
export class OrdersService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);
  history() { return this.http.get<Order[]>(`/api/commandes/client/${this.auth.session()!.clientId}`); }
  find(id: number) { return this.http.get<Order>(`/api/commandes/${id}`); }
}
