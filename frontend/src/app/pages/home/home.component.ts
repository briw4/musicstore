import { Component } from '@angular/core';
import { IconComponent } from '../../shared/icon.component';

@Component({
  selector: 'app-home',
  imports: [IconComponent],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss',
})
export class HomeComponent {
  protected readonly modules = [
    { name: 'Catalogue', icon: 'catalogue', description: 'Les instruments, leurs prix et les stocks disponibles.', tone: 'blue' },
    { name: 'Commandes', icon: 'orders', description: 'Le suivi des achats, du panier à la livraison.', tone: 'peach' },
    { name: 'Clients', icon: 'clients', description: 'Les coordonnées et l’historique de vos clients.', tone: 'green' },
  ] as const;
}
