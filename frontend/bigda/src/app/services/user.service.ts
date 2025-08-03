import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { tap, catchError } from 'rxjs/operators';
import { Observable, BehaviorSubject } from 'rxjs';
import Swal from 'sweetalert2';
import { environment } from 'src/environments/environment';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private readonly BASE_URL = `${environment.apiBaseUrl}/user/auth`;
  private authStatus = new BehaviorSubject<boolean>(this.hasToken());

  constructor(private http: HttpClient) {
  }

  login(credentials: { username: string; password: string }): Observable<any> {
    return this.http.post(`${this.BASE_URL}/users/login`, credentials).pipe(
      tap((res: any) => {
        if (res && res.access_token) {
          localStorage.setItem('token', res.access_token);
          this.updateAuthStatus(true);
        }
      }),
      catchError((err) => {
        console.error('Login error', err);
        throw err;
      })
    );
  }

  logout(): void {
    localStorage.removeItem('token');
    this.updateAuthStatus(false);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  private hasToken(): boolean {
    return !!localStorage.getItem('token');
  }

  updateAuthStatus(isAuthenticated: boolean) {
    this.authStatus.next(isAuthenticated);
  }

  get isAuthenticated$(): Observable<boolean> {
    return this.authStatus.asObservable();
  }

  getDecodedToken(): any | null {
    const token = this.getToken();
    if (!token) return null;
    try {
      const payload = token.split('.')[1];
      return JSON.parse(atob(payload));
    } catch (e) {
      console.error('Invalid token format', e);
      return null;
    }
  }

  getUserId(): string | null {
    return this.getDecodedToken()?.sub || null;
  }

  getUserInfoFromToken(): any | null {
    return this.getDecodedToken();
  }

  register(user: any): Observable<any> {
    return this.http.post(`${this.BASE_URL}/users`, user);
  }

  deleteUser(id: string): Observable<any> {
    return this.http.delete(`${this.BASE_URL}/users/${id}`);
  }

  forgotPassword(username: string): Observable<any> {
    return this.http.put(`${this.BASE_URL}/users/forgot-password?username=${username}`, {});
  }

  sendVerificationEmail(id: string): Observable<any> {
    return this.http.put(`${this.BASE_URL}/users/${id}/send-verification-email`, {});
  }

  getUserRoles(id: string): Observable<any> {
    return this.http.get(`${this.BASE_URL}/users/${id}/roles`);
  }

  getUserInfo(): Observable<any> {
    const token = this.getToken();
    if (!token) throw new Error('Token is missing!');
    const headers = { Authorization: `Bearer ${token}` };
    return this.http.get(`${this.BASE_URL}/userinfo`, { headers }).pipe(
      catchError((error) => {
        console.error('Error retrieving user info:', error);
        throw error;
      })
    );
  }

  updateUserAttributes(userId: string, attributes: { [key: string]: string }): Observable<any> {
    const token = this.getToken();
    if (!token) throw new Error('Token missing');

    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'  // facultatif mais souvent nécessaire
    });

    return this.http.put(
      `${this.BASE_URL}/users/${userId}/attributes`,
      attributes,
      {
        headers,
        responseType: 'text' as 'json'  // ✅ ceci permet d’accepter du texte tout en gardant les types
      }
    );
      }

      updatePassword(userId: string, newPassword: string): Observable<any> {
        const token = this.getToken();
        if (!token) throw new Error('Token missing');

        const headers = new HttpHeaders({
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        });

        const body = { newPassword };

        return this.http.put(
          `${this.BASE_URL}/users/${userId}/password`,
          body,
          { headers, responseType: 'text' as 'json' }
        );
      }

      uploadUserImage(userId: string, file: File): Observable<any> {
        const token = this.getToken();
        if (!token) throw new Error('Token missing');

        const formData = new FormData();
        formData.append('file', file); // ✅ doit matcher @RequestParam("file")

        const headers = new HttpHeaders({
          Authorization: `Bearer ${token}`
        });

        return this.http.post(
          `${this.BASE_URL}/users/${userId}/upload-image`,
          formData,
          { headers, responseType: 'text' as 'json' } // <-- hacky fallback
          );
      }



}
