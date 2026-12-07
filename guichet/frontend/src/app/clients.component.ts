import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { GuichetService } from './guichet.service';
import { Client, euros } from './models';

@Component({
  selector: 'app-clients',
  imports: [FormsModule, RouterLink],
  templateUrl: './clients.component.html'
})
export class ClientsComponent implements OnInit {
  private readonly guichet = inject(GuichetService);
  readonly clients = signal<Client[]>([]);
  readonly erreur = signal('');
  readonly euros = euros;
  recherche = '';

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.guichet.clients(this.recherche).subscribe({
      next: (clients) => this.clients.set(clients),
      error: () => this.erreur.set('Impossible de charger les clients.')
    });
  }
}
