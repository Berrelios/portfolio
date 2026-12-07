import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Client, Compte, Operation, Tableau, TypeCompte, TypeCompteInfo } from './models';

@Injectable({ providedIn: 'root' })
export class GuichetService {
  private readonly http = inject(HttpClient);

  types(): Observable<TypeCompteInfo[]> {
    return this.http.get<TypeCompteInfo[]>('/api/types-compte');
  }

  tableau(): Observable<Tableau> {
    return this.http.get<Tableau>('/api/tableau');
  }

  clients(q?: string): Observable<Client[]> {
    const params = q?.trim() ? new HttpParams().set('q', q.trim()) : undefined;
    return this.http.get<Client[]>('/api/clients', { params });
  }

  client(id: number): Observable<Client> {
    return this.http.get<Client>(`/api/clients/${id}`);
  }

  creerClient(client: Partial<Client>): Observable<Client> {
    return this.http.post<Client>('/api/clients', client);
  }

  comptes(clientId?: number): Observable<Compte[]> {
    const params = clientId ? new HttpParams().set('clientId', clientId) : undefined;
    return this.http.get<Compte[]>('/api/comptes', { params });
  }

  ouvrirCompte(clientId: number, type: TypeCompte, intitule: string): Observable<Compte> {
    return this.http.post<Compte>('/api/comptes', { clientId, type, intitule });
  }

  operations(compteId: number): Observable<Operation[]> {
    return this.http.get<Operation[]>(`/api/comptes/${compteId}/operations`);
  }

  depot(compteId: number, montant: number, libelle: string): Observable<Operation> {
    return this.http.post<Operation>('/api/operations/depot', { compteId, montant, libelle });
  }

  retrait(compteId: number, montant: number, libelle: string): Observable<Operation> {
    return this.http.post<Operation>('/api/operations/retrait', { compteId, montant, libelle });
  }

  virement(compteSourceId: number, compteDestinationId: number, montant: number, libelle: string): Observable<Operation[]> {
    return this.http.post<Operation[]>('/api/operations/virement', { compteSourceId, compteDestinationId, montant, libelle });
  }
}
