export type InstrumentType = 'GUITARE' | 'PIANO' | 'BATTERIE' | 'ACCESSOIRE';

export interface Instrument {
  id: number;
  nom: string;
  marque: string;
  type: InstrumentType;
  prix: number;
  quantiteStock: number;
  description: string | null;
}

export interface CataloguePage {
  contenu: Instrument[];
  page: number;
  taille: number;
  totalElements: number;
  totalPages: number;
}

export const instrumentTypes = [
  { value: 'GUITARE', label: 'Guitares' },
  { value: 'PIANO', label: 'Pianos' },
  { value: 'BATTERIE', label: 'Batteries' },
  { value: 'ACCESSOIRE', label: 'Accessoires' },
] as const;

export function typeLabel(type: InstrumentType): string {
  return instrumentTypes.find((item) => item.value === type)?.label ?? type;
}
