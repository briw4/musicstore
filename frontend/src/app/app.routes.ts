import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./layout/shell.component').then((m) => m.ShellComponent),
    children: [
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
        path: 'connexion', title: 'Connexion | Music Store',
        loadComponent: () => import('./pages/account/auth.component').then((m) => m.AuthComponent),
      },
      {
        path: 'inscription', title: 'Créer un compte | Music Store', data: { register: true },
        loadComponent: () => import('./pages/account/auth.component').then((m) => m.AuthComponent),
      },
      {
        path: 'compte', title: 'Mon compte | Music Store', canActivate: [authGuard],
        loadComponent: () => import('./pages/account/profile.component').then((m) => m.ProfileComponent),
      },
      {
        path: 'panier', title: 'Mon panier | Music Store', canActivate: [authGuard],
        loadComponent: () => import('./pages/cart/cart.component').then((m) => m.CartComponent),
      },
      {
        path: 'commandes', title: 'Mes commandes | Music Store', canActivate: [authGuard],
        loadComponent: () => import('./pages/orders/orders.component').then((m) => m.OrdersComponent),
      },
      {
        path: 'commandes/:id', title: 'Ma commande | Music Store', canActivate: [authGuard],
        loadComponent: () => import('./pages/orders/order.component').then((m) => m.OrderComponent),
      },
      {
        path: '**', title: 'Page introuvable | Music Store',
        loadComponent: () => import('./pages/not-found.component').then((m) => m.NotFoundComponent),
      },
    ],
  },
];
