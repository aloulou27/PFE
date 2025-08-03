import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AbonnementRequest } from '../models/abonnement-request.model';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AbonnementService {

  private apiUrl = `${environment.apiUrl}/api/abonnements`; // mets ici l'URL de ton backend

  constructor(private http: HttpClient) {}

  // POST /create
  createAbonnement(abonnement: AbonnementRequest): Observable<any> {
    return this.http.post(`${this.apiUrl}/create`, abonnement);
  }

  // GET /utilisateur/{id}/details
  getAbonnementDetails(idUtilisateur: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/utilisateur/${idUtilisateur}/details`);
  }

  // GET /utilisateur/{id}
  getAbonnementsByUser(idUtilisateur: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/utilisateur/${idUtilisateur}`);
  }

  // GET /api/abonnements
  getAll(): Observable<any> {
    return this.http.get(this.apiUrl);
  }
}
