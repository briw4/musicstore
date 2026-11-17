import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { tap } from 'rxjs';
import { AuthSession, AuthToken, ClientProfile } from './auth.models';

const storageKey = 'musicstore.session';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly current = signal<AuthSession | null>(null);
  private expiryTimer?: ReturnType<typeof setTimeout>;
  readonly session = this.current.asReadonly();
  readonly token = computed(() => this.current()?.accessToken ?? null);

  constructor() {
    try {
      const raw: unknown = JSON.parse(sessionStorage.getItem(storageKey) ?? 'null');
      if (this.isValid(raw)) this.save(raw);
      else sessionStorage.removeItem(storageKey);
    } catch { sessionStorage.removeItem(storageKey); }
  }

  login(email: string, password: string) {
    return this.http.post<AuthToken>('/api/auth/connexion', { email, password }).pipe(tap((token) => this.accept(token)));
  }

  register(client: ClientProfile, password: string) {
    return this.http.post<AuthToken>('/api/auth/inscription', { client, password }).pipe(tap((token) => this.accept(token)));
  }

  clear(): void {
    clearTimeout(this.expiryTimer);
    this.current.set(null);
    sessionStorage.removeItem(storageKey);
  }

  private accept(token: AuthToken): void {
    const session = { ...token, expiresAt: Date.now() + token.expiresIn * 1000 };
    if (!this.isValid(session)) throw new Error('Invalid authentication response');
    this.save(session);
  }

  private save(session: AuthSession): void {
    clearTimeout(this.expiryTimer);
    this.current.set(session);
    sessionStorage.setItem(storageKey, JSON.stringify(session));
    this.expiryTimer = setTimeout(() => this.clear(), session.expiresAt - Date.now());
  }

  private isValid(value: unknown): value is AuthSession {
    if (!value || typeof value !== 'object') return false;
    const session = value as Partial<AuthSession>;
    return typeof session.accessToken === 'string' && /^[\w-]+\.[\w-]+\.[\w-]+$/.test(session.accessToken)
      && session.tokenType === 'Bearer' && Number.isSafeInteger(session.clientId) && session.clientId! > 0
      && (session.role === 'CLIENT' || session.role === 'ADMIN')
      && typeof session.expiresAt === 'number' && Number.isFinite(session.expiresAt)
      && session.expiresAt > Date.now() && session.expiresAt <= Date.now() + 86_400_000;
  }
}
