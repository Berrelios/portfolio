import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Classe, Eleve, EleveForm } from './models';

@Injectable({ providedIn: 'root' })
export class EcoleService {
  private readonly http = inject(HttpClient);

  classes(): Observable<Classe[]> {
    return this.http.get<Classe[]>('/api/classes');
  }

  eleves(classeId?: number | null, q?: string): Observable<Eleve[]> {
    let params = new HttpParams();
    if (classeId) {
      params = params.set('classeId', classeId);
    }
    if (q?.trim()) {
      params = params.set('q', q.trim());
    }
    return this.http.get<Eleve[]>('/api/eleves', { params });
  }

  eleve(id: number): Observable<Eleve> {
    return this.http.get<Eleve>(`/api/eleves/${id}`);
  }

  creer(form: EleveForm): Observable<Eleve> {
    return this.http.post<Eleve>('/api/eleves', form);
  }

  modifier(id: number, form: EleveForm): Observable<Eleve> {
    return this.http.put<Eleve>(`/api/eleves/${id}`, form);
  }

  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`/api/eleves/${id}`);
  }
}
