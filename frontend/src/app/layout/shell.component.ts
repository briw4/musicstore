import { BreakpointObserver } from '@angular/cdk/layout';
import { Component, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { map } from 'rxjs';
import { IconComponent } from '../shared/icon.component';

@Component({
  selector: 'app-shell',
  imports: [RouterLink, RouterLinkActive, RouterOutlet, MatButtonModule,
    MatListModule, MatSidenavModule, IconComponent],
  templateUrl: './shell.component.html',
  styleUrl: './shell.component.scss',
})
export class ShellComponent {
  protected readonly isMobile = toSignal(inject(BreakpointObserver)
    .observe('(max-width: 899px)').pipe(map((state) => state.matches)),
    { initialValue: false });
  protected readonly mobileOpen = signal(false);
  protected readonly upcoming = [
    { label: 'Catalogue', icon: 'catalogue' },
    { label: 'Commandes', icon: 'orders' },
    { label: 'Clients', icon: 'clients' },
    { label: 'Statistiques', icon: 'chart' },
  ] as const;
}
