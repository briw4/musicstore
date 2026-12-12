import { Instrument, InstrumentType } from './catalogue.models';

export interface CartLine { instrument: Instrument; quantite: number; sousTotal: number; }
export interface Cart { id: number; clientId: number; articles: CartLine[]; montantTotal: number; }

export interface OrderLine {
  instrumentId: number;
  nom: string;
  marque: string;
  type: InstrumentType;
  prixUnitaire: number;
  quantite: number;
  sousTotal: number;
}

export interface Order {
  id: number;
  clientId: number;
  dateCommande: string;
  montant: number;
  statut: 'EN_ATTENTE' | 'VALIDEE' | 'EXPEDIEE' | 'LIVREE';
  articles: OrderLine[];
}

export const orderStatus: Record<Order['statut'], string> = {
  EN_ATTENTE: 'En attente', VALIDEE: 'Validée', EXPEDIEE: 'Expédiée', LIVREE: 'Livrée',
};
