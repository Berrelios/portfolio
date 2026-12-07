import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { GuichetService } from './guichet.service';
import { Tableau, euros, libelleOperation } from './models';

@Component({
  selector: 'app-tableau',
  imports: [RouterLink],
  templateUrl: './tableau.component.html'
})
export class TableauComponent implements OnInit {
  private readonly guichet = inject(GuichetService);
  readonly tableau = signal<Tableau | null>(null);
  readonly erreur = signal('');
  readonly euros = euros;
  readonly libelleOperation = libelleOperation;

  ngOnInit(): void {
    this.guichet.tableau().subscribe({
      next: (tableau) => this.tableau.set(tableau),
      error: () => this.erreur.set('Impossible de joindre le guichet. Démarrez l’API sur le port 8081.')
    });
  }
}
