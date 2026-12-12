import { HttpErrorResponse } from '@angular/common/http';

export function apiError(error: unknown, fallback = 'Cette opération a échoué. Réessayez.'): string {
  if (!(error instanceof HttpErrorResponse)) return fallback;
  if (error.status === 0) return 'Le magasin est momentanément inaccessible. Réessayez dans un instant.';
  if (error.status === 401) return 'Votre connexion a expiré ou vos identifiants sont incorrects. Connectez-vous à nouveau.';
  if (error.status === 403) return 'Vous ne pouvez pas accéder à cette ressource.';
  const detail: unknown = error.error?.detail;
  return typeof detail === 'string' && detail.length <= 500 ? detail : fallback;
}
