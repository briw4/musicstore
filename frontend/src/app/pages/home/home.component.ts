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
    { name: 'Catalogue', icon: 'catalogue', description: 'Les instruments, leurs prix et les stocks disponibles.', tone: 'blue' },
    { name: 'Commandes', icon: 'orders', description: 'Vos achats et leur état d’avancement, à tout moment.', tone: 'peach' },
    { name: 'Mon compte', icon: 'clients', description: 'Vos coordonnées et votre espace personnel.', tone: 'green' },
  ] as const;
}
