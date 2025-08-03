import { Injectable } from '@angular/core';

declare const window: any;

@Injectable({
  providedIn: 'root',
})
export class EnvService {
  public baseUrl: string;
  public baseUserUrl: string;
  public contactApiUrl: string;


  constructor() {
    this.baseUrl = window.__env?.baseUrl || '';
    this.baseUserUrl = window.__env?.baseUserUrl || '';
    this.contactApiUrl = window.__env?.contactApiUrl || '';

  }
}
