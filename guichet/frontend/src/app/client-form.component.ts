import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { GuichetService } from './guichet.service';

@Component({
  selector: 'app-client-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './client-form.component.html'
})
export class ClientFormComponent {
  private readonly guichet = inject(GuichetService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  readonly erreur = signal('');

  readonly form = this.fb.nonNullable.group({
    nom: ['', Validators.required],
    prenom: ['', Validators.required],
    dateNaissance: ['', Validators.required],
    telephone: ['', Validators.required],
    email: [''],
    adresse: [''],
    ville: ['']
  });

  enregistrer(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.guichet.creerClient(this.form.getRawValue()).subscribe({
      next: (client) => this.router.navigate(['/clients', client.id]),
      error: (reponse) => this.erreur.set(reponse?.error?.message ?? 'Enregistrement impossible.')
    });
  }
}
