import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';

@Injectable({ providedIn: 'root' })
export class MatchService {
  private baseUrl = `${environment.apiBaseUrl}/equipe/api/matchs`;

  constructor(private http: HttpClient) {}

  createMatch(matchData: any, userId: string): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/create/${userId}`, matchData);
  }

  getMatchesByUser(userId: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/by-user/${userId}`);
  }

  getMatchById(userId: string, matchId: string): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/${userId}/${matchId}`);
  }
}
