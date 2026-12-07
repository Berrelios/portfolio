import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EcoleService } from './ecole.service';
import { Classe } from './models';

@Component({
  selector: 'app-tableau-de-bord',
  imports: [RouterLink],
  templateUrl: './tableau-de-bord.component.html'
})
export class TableauDeBordComponent implements OnInit {
  private readonly ecole = inject(EcoleService);

  readonly classes = signal<Classe[]>([]);
  readonly erreur = signal('');

  ngOnInit(): void {
    this.ecole.classes().subscribe({
      next: (classes) => this.classes.set(classes),
      error: () => this.erreur.set('Impossible de joindre le serveur. Démarrez l’API Java sur le port 8080.')
    });
  }

  total(): number {
    return this.classes().reduce((somme, classe) => somme + classe.effectif, 0);
  }
}
