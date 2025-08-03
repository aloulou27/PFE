import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';

@Injectable({
  providedIn: 'root'
})
export class SupersetService {
  private baseUrl = `${environment.apiBaseUrl}/equipe/api/superset`;

  constructor(private http: HttpClient ) {

  }

  // 🎯 Token pour le dashboard global (tous les matchs de l'utilisateur)
  getGeneralToken(userId: string): Observable<string> {
    const params = new HttpParams().set('userId', userId);
    return this.http.get(`${this.baseUrl}/superset/token/general`, {
      params,
      responseType: 'text'
    });
  }

  // 🎯 Token pour un match spécifique (via topic)
  getSpecificToken(topic: string): Observable<string> {
    const params = new HttpParams().set('topic', topic);
    return this.http.get(`${this.baseUrl}/superset/token/match`, {
      params,
      responseType: 'text'
    });
  }
}
