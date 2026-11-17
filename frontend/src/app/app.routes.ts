import { Routes } from '@angular/router';
import { ShellComponent } from './layout/shell.component';

export const routes: Routes = [
  {
    path: '', component: ShellComponent, children: [
      { path: '', pathMatch: 'full', redirectTo: 'accueil' },
      {
        path: 'accueil', title: 'Accueil | Music Store',
        loadComponent: () => import('./pages/home/home.component').then((m) => m.HomeComponent),
      },
      {
        path: 'catalogue', title: 'Instruments | Music Store',
        loadComponent: () => import('./pages/catalogue/catalogue.component').then((m) => m.CatalogueComponent),
      },
      {
        path: 'instruments/:id', title: 'Instrument | Music Store',
        loadComponent: () => import('./pages/catalogue/instrument.component').then((m) => m.InstrumentComponent),
      },
      {
        path: '**', title: 'Page introuvable | Music Store',
        loadComponent: () => import('./pages/not-found.component').then((m) => m.NotFoundComponent),
      },
    ],
  },
];
