import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { UserService } from 'src/app/services/user.service';

@Component({
  selector: 'app-signup',
  templateUrl: './signup.component.html',
  styleUrls: ['./signup.component.css']
})
export class SignupComponent {
  user = {
    username: '',
    password: '',
    firstName: '',
    lastName: '',
    telephone: '',
    sexe: ''
  };

  errorMessage: string = '';

  constructor(
    private userService: UserService,
    private router: Router
  ) {}

  signup() {
    this.userService.register(this.user).subscribe({
      next: () => {
        alert('Inscription réussie ! Veuillez vérifier votre email avant de vous connecter.');
        this.router.navigate(['/signin']);
      },
      error: () => {
        this.errorMessage = 'Erreur lors de l’inscription. Veuillez réessayer.';
      }
    });
  }
}
