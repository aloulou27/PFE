import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { EnvService } from 'src/app/services/core/env.service';

@Component({
  selector: 'app-contact',
  templateUrl: './contact.component.html',
  styleUrls: ['./contact.component.css']
})
export class ContactComponent {
  formData = {
    nom: '',
    email: '',
    objet: '',
    telephone: '',
    message: ''
  };

  submitted = false;
  success = false;
  error = false;

  constructor(private http: HttpClient, private env: EnvService) {}

  envoyerMessage() {
    this.submitted = true;

    if (
      this.formData.nom &&
      this.formData.email &&
      this.formData.objet &&
      this.formData.telephone &&
      this.formData.message
    ) {
      const url = `${this.env.contactApiUrl}/envoyer`;

      this.http.post(url, this.formData).subscribe({
        next: () => {
          this.success = true;
          this.error = false;
          this.formData = { nom: '', email: '', objet: '', telephone: '', message: '' };
          this.submitted = false;
        },
        error: () => {
          this.error = true;
          this.success = false;
        }
      });
    }
  }
}
