import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { HttpHeaders } from '@angular/common/http';
import { environment } from 'src/environments/environment';
@Injectable({
  providedIn: 'root'
})
export class EquipeService {
  private baseUrl = `${environment.apiBaseUrl}/equipe/api/equipes`;

  constructor(private http: HttpClient) {}

  getEquipesByUser(userId: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/created-by/${userId}`);
  }

  createEquipe(userId: string, formData: FormData): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/create/${userId}`, formData);
  }

  deleteEquipe(equipeId: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/delete/${equipeId}`);
  }

  updateEquipe(id: number, updatedEquipe: any): Observable<any> {
    return this.http.put(`${this.baseUrl}/update/${id}`, updatedEquipe);
  }
}

