import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { GuichetService } from './guichet.service';
import { Client, Compte, Operation, TypeCompte, TypeCompteInfo, euros, libelleOperation } from './models';

@Component({
  selector: 'app-client-detail',
  imports: [FormsModule, RouterLink],
  templateUrl: './client-detail.component.html'
})
export class ClientDetailComponent implements OnInit {
  private readonly guichet = inject(GuichetService);
  private readonly route = inject(ActivatedRoute);

  readonly client = signal<Client | null>(null);
  readonly comptes = signal<Compte[]>([]);
  readonly operations = signal<Operation[]>([]);
  readonly types = signal<TypeCompteInfo[]>([]);
  readonly erreur = signal('');
  readonly euros = euros;
  readonly libelleOperation = libelleOperation;
  type: TypeCompte = 'COURANT';
  intitule = '';
  compteSelectionne: number | null = null;

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.guichet.types().subscribe((types) => this.types.set(types));
    this.guichet.client(id).subscribe({
      next: (client) => this.client.set(client),
      error: () => this.erreur.set('Client introuvable.')
    });
    this.chargerComptes(id);
  }

  ouvrir(): void {
    const client = this.client();
    if (!client) {
      return;
    }
    this.guichet.ouvrirCompte(client.id, this.type, this.intitule).subscribe({
      next: () => {
        this.intitule = '';
        this.chargerComptes(client.id);
        this.guichet.client(client.id).subscribe((frais) => this.client.set(frais));
      },
      error: (reponse) => this.erreur.set(reponse?.error?.message ?? 'Ouverture impossible.')
    });
  }

  voir(compte: Compte): void {
    this.compteSelectionne = compte.id;
    this.guichet.operations(compte.id).subscribe((operations) => this.operations.set(operations));
  }

  private chargerComptes(clientId: number): void {
    this.guichet.comptes(clientId).subscribe((comptes) => {
      this.comptes.set(comptes);
      if (comptes.length > 0) {
        this.voir(comptes[0]);
      }
    });
  }
}
