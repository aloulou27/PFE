import { Injectable } from '@angular/core';
import { Resolve } from '@angular/router';
import { Observable, of } from 'rxjs';
import { delay } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class LoaderResolver implements Resolve<boolean> {
  resolve(): Observable<boolean> {
    // Simule un temps de chargement (à adapter selon ton besoin)
    return of(true).pipe(delay(500));
  }
}
