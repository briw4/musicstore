import { Component, computed, input, signal } from '@angular/core';
import { Instrument } from '../core/catalogue.models';

const photos: Record<string, string> = {
  'fender stratocaster': 'fender-stratocaster.png',
  'fender telecaster': 'fender-telecaster.png',
  'yamaha fg800': 'yamaha-fg800.jpg',
  'yamaha p45': 'yamaha-p45.jpg',
  'yamaha stage custom': 'yamaha-stage-custom.jpg',
  'roland fp10': 'roland-fp10.jpg',
  'roland td07': 'roland-td07.jpg',
  'dunlop mediator': 'dunlop-mediator.jpg',
  'ernie ball cordes': 'ernie-ball-cordes.png',
  'korg accordeur': 'korg-accordeur.jpg',
};

@Component({
  selector: 'app-product-image',
  template: `
    <img [src]="source()" [alt]="alt()" [loading]="eager() ? 'eager' : 'lazy'" [class.thumbnail]="compact()"
      (error)="failed.set(source())" width="600" height="400">
  `,
  styles: `:host { display: block; width: 100%; height: 100%; }
    img { display: block; width: 100%; height: 100%; object-fit: contain; padding: 24px; }
    img.thumbnail { padding: 4px; }`,
})
export class ProductImageComponent {
  readonly instrument = input.required<Pick<Instrument, 'nom' | 'marque'>>();
  readonly eager = input(false);
  readonly compact = input(false);
  protected readonly failed = signal('');
  private readonly photo = computed(() => photos[`${this.instrument().marque} ${this.instrument().nom}`
    .normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase()]);
  protected readonly source = computed(() => {
    const photo = this.photo() ? `/images/instruments/${this.photo()}` : '';
    return photo && this.failed() !== photo ? photo : '/images/instruments/unavailable.svg';
  });
  protected readonly alt = computed(() => this.source().endsWith('.svg') ? 'Photo non disponible'
    : `${this.instrument().marque} ${this.instrument().nom}`);
}
