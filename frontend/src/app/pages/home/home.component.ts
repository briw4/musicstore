import { Component } from '@angular/core';
import { IconComponent } from '../../shared/icon.component';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-home',
  imports: [IconComponent, RouterLink, MatButtonModule],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss',
})
export class HomeComponent {
  protected readonly modules = [
    { name: 'Catalogue', icon: 'catalogue', description: 'Photos, prix et disponibilités des instruments.' },
    { name: 'Commandes', icon: 'orders', description: 'Consultez vos achats et leur statut.' },
    { name: 'Mon compte', icon: 'clients', description: 'Vos coordonnées et votre connexion.' },
  ] as const;
}
