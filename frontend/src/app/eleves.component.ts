import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { EcoleService } from './ecole.service';
import { Classe, Eleve } from './models';

@Component({
  selector: 'app-eleves',
  imports: [RouterLink, FormsModule],
  templateUrl: './eleves.component.html'
})
export class ElevesComponent implements OnInit {
  private readonly ecole = inject(EcoleService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly classes = signal<Classe[]>([]);
  readonly eleves = signal<Eleve[]>([]);
  readonly erreur = signal('');
  recherche = '';
  classeId: number | null = null;

  ngOnInit(): void {
    this.ecole.classes().subscribe({
      next: (classes) => this.classes.set(classes),
      error: () => this.erreur.set('Impossible de charger les classes.')
    });

    this.route.queryParamMap.subscribe((params) => {
      const valeur = params.get('classeId');
      this.classeId = valeur ? Number(valeur) : null;
      this.charger();
    });
  }

  charger(): void {
    this.ecole.eleves(this.classeId, this.recherche).subscribe({
      next: (eleves) => {
        this.eleves.set(eleves);
        this.erreur.set('');
      },
      error: () => this.erreur.set('Impossible de charger les élèves.')
    });
  }

  filtrer(classeId: number | null): void {
    this.router.navigate(['/eleves'], {
      queryParams: classeId ? { classeId } : {}
    });
  }

  sexe(eleve: Eleve): string {
    return eleve.sexe === 'FEMININ' ? 'Fille' : 'Garçon';
  }
}
