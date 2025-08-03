import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { UserService } from 'src/app/services/user.service';
import { AbonnementService } from 'src/app/services/abonnement.service';
import { AbonnementRequest } from 'src/app/models/abonnement-request.model';

@Component({
  selector: 'app-signin',
  templateUrl: './signin.component.html',
  styleUrls: ['./signin.component.css']
})
export class SigninComponent {
  email: string = '';
  password: string = '';
  errorMessage: string = '';
  resetEmail: string = '';
  resetMessage: string = '';

  constructor(
    private userService: UserService,
    private abonnementService: AbonnementService,
    private router: Router
  ) {}

  login() {
    const credentials = { username: this.email, password: this.password };

    this.userService.login(credentials).subscribe(
      response => {
        console.log('Login successful:', response);
        sessionStorage.setItem('access_token', response.access_token);
        sessionStorage.setItem('refresh_token', response.refresh_token);
        sessionStorage.setItem('NotLoggedIn', 'false');

        const token = response.access_token;
        const decodedToken = this.getDecodedToken(token);
        const idUtilisateur = decodedToken?.sub;

        const idOffre = localStorage.getItem('offreSelectionnee');

        if (idUtilisateur && idOffre) {
          const abonnement: AbonnementRequest = {
            idOffre: +idOffre,
            idUtilisateur,
            typeAbonnement: 'NOUVEAU'
          };

          this.abonnementService.createAbonnement(abonnement).subscribe({
            next: () => {
              alert('Connexion + abonnement réussi !');
              localStorage.removeItem('offreSelectionnee');
              this.router.navigate(['/Matchs']);
            },
            error: () => {
              alert("Connexion réussie, mais échec de l’abonnement.");
              this.router.navigate(['/Matchs']);
            }
          });
        } else {
          this.router.navigate(['/Matchs']);
        }
      },
      error => {
        console.error('Login failed:', error);
        this.errorMessage = 'Invalid email or password.';
      }
    );
  }

  resetPassword() {
    if (!this.resetEmail) {
      this.resetMessage = "Please enter a valid email.";
      return;
    }

    this.userService.forgotPassword(this.resetEmail).subscribe(
      response => {
        console.log('Reset password email sent:', response);
        this.resetMessage = "A password reset link has been sent to your email.";
      },
      error => {
        console.error('Error sending reset password email:', error);
        this.resetMessage = "Failed to send reset email. Please try again.";
      }
    );
  }

  getDecodedToken(token: string): any | null {
    try {
      const payload = token.split('.')[1];
      return JSON.parse(atob(payload));
    } catch (e) {
      console.error('Token decoding failed:', e);
      return null;
    }
  }
}
