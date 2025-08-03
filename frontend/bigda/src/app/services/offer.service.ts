import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';


export interface Offer {
  id: number;
  nom: string;
  description: string;
  prix: number;
  duree: number;
}

@Injectable({
  providedIn: 'root'
})
export class OfferService {
  private apiUrl = 'http://localhost:8084/api/offres';

  constructor(private http: HttpClient) {}

  getAllOffers(): Observable<Offer[]> {
    return this.http.get<any[]>(this.apiUrl).pipe(
      // on transforme les champs pour les adapter à l'interface Offer
      map(data => data.map(o => ({
        id: o.id,
        nom: o.nomOffre,
        description: o.caracteristique,
        prix: o.prix,
        duree: o.duree
      })))
    );
  }
}
