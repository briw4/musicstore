export interface ClientProfile {
  id?: number;
  nom: string;
  prenom: string;
  email: string;
  telephone: string | null;
}

export interface AuthToken {
  accessToken: string;
  tokenType: 'Bearer';
  expiresIn: number;
  clientId: number;
  role: 'CLIENT' | 'ADMIN';
}

export interface AuthSession extends AuthToken { expiresAt: number; }

export function safeReturnUrl(value: string | null): string {
  return value && /^\/(catalogue|instruments\/\d+|panier|commandes|compte)(?:[/?#]|$)/.test(value)
    && !value.includes('\\') ? value : '/catalogue';
}
