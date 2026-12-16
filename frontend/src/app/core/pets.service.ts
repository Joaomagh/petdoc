import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map, shareReplay } from 'rxjs';
import {
  Dashboard,
  PetDetalhes,
  PetPayload,
  PetResponse,
  Raca,
  VacinaModelo,
  VacinaPayload,
  VacinaResponse,
} from './models';

@Injectable({ providedIn: 'root' })
export class PetsService {
  private readonly http = inject(HttpClient);
  private readonly racasCache = new Map<string, Observable<string[]>>();

  dashboard(): Observable<Dashboard> {
    return this.http.get<Dashboard>('/api/dashboard');
  }

  criarPet(payload: PetPayload): Observable<PetResponse> {
    return this.http.post<PetResponse>('/api/dashboard/pets', payload);
  }

  atualizarPet(id: number, payload: PetPayload): Observable<PetResponse> {
    return this.http.put<PetResponse>(`/api/dashboard/pets/${id}`, payload);
  }

  excluirPet(id: number): Observable<PetResponse> {
    return this.http.delete<PetResponse>(`/api/dashboard/pets/${id}`);
  }

  racas(especie: string): Observable<string[]> {
    let cache = this.racasCache.get(especie);
    if (!cache) {
      const params = new HttpParams().set('especie', especie);
      cache = this.http.get<Raca[]>('/api/racas', { params }).pipe(
        map((lista) => lista.map((r) => r.name)),
        shareReplay(1),
      );
      this.racasCache.set(especie, cache);
    }
    return cache;
  }

  detalhes(petId: number): Observable<PetDetalhes> {
    return this.http.get<PetDetalhes>(`/api/pets/${petId}`);
  }

  vacinasModelo(petId: number): Observable<VacinaModelo[]> {
    return this.http.get<VacinaModelo[]>(`/api/pets/${petId}/vacinas-modelo`);
  }

  criarVacina(petId: number, payload: VacinaPayload): Observable<VacinaResponse> {
    return this.http.post<VacinaResponse>(`/api/pets/${petId}/vacinas`, payload);
  }

  atualizarVacina(petId: number, vacinaId: number, payload: VacinaPayload): Observable<VacinaResponse> {
    return this.http.put<VacinaResponse>(`/api/pets/${petId}/vacinas/${vacinaId}`, payload);
  }

  excluirVacina(petId: number, vacinaId: number): Observable<VacinaResponse> {
    return this.http.delete<VacinaResponse>(`/api/pets/${petId}/vacinas/${vacinaId}`);
  }

  carteiraDigital(petId: number): Observable<Blob> {
    return this.http.get(`/api/pets/${petId}/carteira-digital`, { responseType: 'blob' });
  }
}
