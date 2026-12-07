import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { EcoleService } from './ecole.service';
import { Classe, Eleve, Sexe } from './models';

@Component({
  selector: 'app-eleve-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './eleve-form.component.html'
})
export class EleveFormComponent implements OnInit {
  private readonly ecole = inject(EcoleService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);

  readonly classes = signal<Classe[]>([]);
  readonly erreur = signal('');
  readonly enregistrement = signal(false);
  eleveId: number | null = null;

  readonly liens = ['Mère', 'Père', 'Tuteur', 'Tutrice', 'Autre'];

  readonly form = this.fb.nonNullable.group({
    nom: ['', [Validators.required, Validators.maxLength(80)]],
    prenom: ['', [Validators.required, Validators.maxLength(80)]],
    dateNaissance: ['', Validators.required],
    sexe: ['FEMININ' as Sexe, Validators.required],
    adresse: [''],
    codePostal: ['', Validators.pattern(/^$|^[0-9]{5}$/)],
    ville: [''],
    classeId: [null as number | null, Validators.required],
    dateInscription: ['2026-09-01', Validators.required],
    nomResponsable: ['', Validators.required],
    lienResponsable: ['Mère', Validators.required],
    telephoneResponsable: ['', Validators.required],
    emailResponsable: ['', Validators.pattern(/^$|^[^@\s]+@[^@\s]+\.[^@\s]+$/)],
    remarques: ['']
  });

  ngOnInit(): void {
    this.ecole.classes().subscribe({
      next: (classes) => this.classes.set(classes),
      error: () => this.erreur.set('Impossible de charger les classes.')
    });

    const id = this.route.snapshot.paramMap.get('id');
    if (id && id !== 'nouveau') {
      this.eleveId = Number(id);
      this.ecole.eleve(this.eleveId).subscribe({
        next: (eleve) => this.remplir(eleve),
        error: () => this.erreur.set('Cette fiche élève est introuvable.')
      });
    }
  }

  titre(): string {
    return this.eleveId ? 'Modifier la fiche' : 'Inscrire un élève';
  }

  enregistrer(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enregistrement.set(true);
    const valeur = this.form.getRawValue();
    const requete = this.eleveId
      ? this.ecole.modifier(this.eleveId, valeur)
      : this.ecole.creer(valeur);

    requete.subscribe({
      next: (eleve) => this.router.navigate(['/eleves'], { queryParams: { classeId: eleve.classeId } }),
      error: (reponse) => {
        this.enregistrement.set(false);
        this.erreur.set(reponse?.error?.message ?? 'L’enregistrement a échoué.');
      }
    });
  }

  supprimer(): void {
    if (!this.eleveId) {
      return;
    }
    const nom = `${this.form.controls.prenom.value} ${this.form.controls.nom.value}`.trim();
    if (!confirm(`Retirer ${nom} de l’école ? Cette action est définitive.`)) {
      return;
    }
    this.ecole.supprimer(this.eleveId).subscribe({
      next: () => this.router.navigate(['/eleves']),
      error: () => this.erreur.set('La suppression a échoué.')
    });
  }

  invalide(champ: keyof typeof this.form.controls): boolean {
    const controle = this.form.controls[champ];
    return controle.invalid && controle.touched;
  }

  private remplir(eleve: Eleve): void {
    this.form.patchValue({
      nom: eleve.nom,
      prenom: eleve.prenom,
      dateNaissance: eleve.dateNaissance,
      sexe: eleve.sexe,
      adresse: eleve.adresse ?? '',
      codePostal: eleve.codePostal ?? '',
      ville: eleve.ville ?? '',
      classeId: eleve.classeId,
      dateInscription: eleve.dateInscription,
      nomResponsable: eleve.nomResponsable,
      lienResponsable: eleve.lienResponsable,
      telephoneResponsable: eleve.telephoneResponsable,
      emailResponsable: eleve.emailResponsable ?? '',
      remarques: eleve.remarques ?? ''
    });
  }
}
