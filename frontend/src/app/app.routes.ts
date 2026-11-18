import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./layout/shell.component').then((m) => m.ShellComponent),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'accueil' },
      {
        path: 'accueil', title: 'Accueil | Griffon Musique',
        loadComponent: () => import('./pages/home/home.component').then((m) => m.HomeComponent),
      },
      {
        path: 'catalogue', title: 'Instruments | Griffon Musique',
        loadComponent: () => import('./pages/catalogue/catalogue.component').then((m) => m.CatalogueComponent),
      },
      {
        path: 'instruments/:id', title: 'Instrument | Griffon Musique',
        loadComponent: () => import('./pages/catalogue/instrument.component').then((m) => m.InstrumentComponent),
      },
      {
        path: 'connexion', title: 'Connexion | Griffon Musique',
        loadComponent: () => import('./pages/account/auth.component').then((m) => m.AuthComponent),
      },
      {
        path: 'inscription', title: 'Créer un compte | Griffon Musique', data: { register: true },
        loadComponent: () => import('./pages/account/auth.component').then((m) => m.AuthComponent),
      },
      {
        path: 'compte', title: 'Mon compte | Griffon Musique', canActivate: [authGuard],
        loadComponent: () => import('./pages/account/profile.component').then((m) => m.ProfileComponent),
      },
      {
        path: 'panier', title: 'Mon panier | Griffon Musique', canActivate: [authGuard],
        loadComponent: () => import('./pages/cart/cart.component').then((m) => m.CartComponent),
      },
      {
        path: 'commandes', title: 'Mes commandes | Griffon Musique', canActivate: [authGuard],
        loadComponent: () => import('./pages/orders/orders.component').then((m) => m.OrdersComponent),
      },
      {
        path: 'commandes/:id', title: 'Ma commande | Griffon Musique', canActivate: [authGuard],
        loadComponent: () => import('./pages/orders/order.component').then((m) => m.OrderComponent),
      },
      {
        path: '**', title: 'Page introuvable | Griffon Musique',
        loadComponent: () => import('./pages/not-found.component').then((m) => m.NotFoundComponent),
      },
    ],
  },
];
