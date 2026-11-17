import { Component, input } from '@angular/core';

const paths = {
  home: 'M3 10 12 3l9 7M5 9v12h5v-7h4v7h5V9',
  music: 'M9 18V5l12-2v13M9 8l12-2M3 18a3 3 0 1 0 6 0 3 3 0 1 0-6 0M15 16a3 3 0 1 0 6 0 3 3 0 1 0-6 0',
  catalogue: 'M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h6v6h-6z',
  orders: 'M5 4h14v17l-3-2-4 2-4-2-3 2ZM9 8h6M9 12h6',
  clients: 'M9 3a4 4 0 1 0 0 8 4 4 0 1 0 0-8M2 21v-3a5 5 0 0 1 5-5h4a5 5 0 0 1 5 5v3M17 4a4 4 0 0 1 0 7M18 14a5 5 0 0 1 4 5v2',
  chart: 'M4 4v16h17M8 16v-5M13 16V7M18 16v-3',
  menu: 'M4 6h16M4 12h16M4 18h16',
  cart: 'M3 3h2l3 13h11l2-9H6M9 21h.01M18 21h.01',
  external: 'M14 3h7v7M21 3 11 13M10 3H4v17h17v-6',
} as const;

@Component({
  selector: 'app-icon',
  template: `
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"
      stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" focusable="false">
      <path [attr.d]="paths[name()]" />
    </svg>
  `,
  styles: `:host { display: inline-flex; width: 22px; height: 22px; flex-shrink: 0; }
    svg { width: 100%; height: 100%; }`,
})
export class IconComponent {
  readonly name = input.required<keyof typeof paths>();
  protected readonly paths = paths;
}
