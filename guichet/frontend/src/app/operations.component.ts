import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { GuichetService } from './guichet.service';
import { Compte, euros } from './models';

@Component({
  selector: 'app-operations',
  imports: [ReactiveFormsModule],
  templateUrl: './operations.component.html'
})
export class OperationsComponent implements OnInit {
  private readonly guichet = inject(GuichetService);
  private readonly fb = inject(FormBuilder);
  readonly comptes = signal<Compte[]>([]);
  readonly erreur = signal('');
  readonly succes = signal('');
  readonly euros = euros;

  readonly form = this.fb.nonNullable.group({
    nature: ['DEPOT' as 'DEPOT' | 'RETRAIT' | 'VIREMENT', Validators.required],
    compteId: [null as number | null, Validators.required],
    compteDestinationId: [null as number | null],
    montant: [null as number | null, [Validators.required, Validators.min(0.01)]],
    libelle: ['']
  });

  ngOnInit(): void {
    this.charger();
  }

  enregistrer(): void {
    if (this.form.invalid || this.form.controls.compteId.value == null || this.form.controls.montant.value == null) {
      this.form.markAllAsTouched();
      return;
    }
    const valeur = this.form.getRawValue();
    const compteId = valeur.compteId as number;
    const montant = Number(valeur.montant);
    this.erreur.set('');
    this.succes.set('');

    const suite = {
      next: () => {
        this.succes.set('Opération enregistrée.');
        this.form.controls.montant.reset();
        this.form.controls.libelle.reset();
        this.charger();
      },
      error: (reponse: { error?: { message?: string } }) => this.erreur.set(reponse?.error?.message ?? 'Opération refusée.')
    };

    if (valeur.nature === 'DEPOT') {
      this.guichet.depot(compteId, montant, valeur.libelle).subscribe(suite);
    } else if (valeur.nature === 'RETRAIT') {
      this.guichet.retrait(compteId, montant, valeur.libelle).subscribe(suite);
    } else if (valeur.compteDestinationId != null) {
      this.guichet.virement(compteId, valeur.compteDestinationId, montant, valeur.libelle).subscribe(suite);
    } else {
      this.erreur.set('Choisissez le compte destinataire.');
    }
  }

  private charger(): void {
    this.guichet.comptes().subscribe({
      next: (comptes) => this.comptes.set(comptes),
      error: () => this.erreur.set('Impossible de charger les comptes.')
    });
  }
}
