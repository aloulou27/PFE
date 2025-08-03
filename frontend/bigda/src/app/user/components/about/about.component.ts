import { HttpClient } from '@angular/common/http';
import { Component, AfterViewInit } from '@angular/core';
import { EnvService } from 'src/app/services/core/env.service';
import Swiper from 'swiper';
import { Navigation, Pagination } from 'swiper/modules';

@Component({
  selector: 'app-about',
  templateUrl: './about.component.html',
  styleUrls: ['./about.component.css'],
})
export class AboutComponent implements AfterViewInit {
  formData = {
    nom: '',
    email: '',
    objet: '',
    telephone: '',
    message: '',
  };

  submitted = false;
  success = false;
  error = false;

  constructor(private http: HttpClient, private env: EnvService) {}

  ngAfterViewInit() {
    new Swiper('#leaders-swiper', {
      modules: [Navigation, Pagination],
      loop: true,
      slidesPerView: 1,
      spaceBetween: 8,
      pagination: { el: '.swiper-pagination', clickable: true },
      breakpoints: {
        480: { slidesPerView: 2 },
        700: { slidesPerView: 3 },
        900: { slidesPerView: 4 },
        1160: { slidesPerView: 5 },
        1500: { slidesPerView: 6 },
      },
    });

    new Swiper('#brands-swiper', {
      modules: [Pagination],
      loop: true,
      slidesPerView: 2,
      spaceBetween: 8,
      pagination: { el: '.swiper-pagination', clickable: true },
      breakpoints: {
        500: { slidesPerView: 3 },
        650: { slidesPerView: 4 },
        900: { slidesPerView: 5 },
        1100: { slidesPerView: 6 },
      },
    });
  }

  envoyerMessage() {
    this.submitted = true;

    if (
      this.formData.nom &&
      this.formData.email &&
      this.formData.objet &&
      this.formData.telephone &&
      this.formData.message
    ) {
      const apiUrl = `${this.env.contactApiUrl}/envoyer`;

      this.http.post(apiUrl, this.formData).subscribe({
        next: () => {
          this.success = true;
          this.error = false;
          this.formData = {
            nom: '',
            email: '',
            objet: '',
            telephone: '',
            message: '',
          };
          this.submitted = false;
        },
        error: () => {
          this.error = true;
          this.success = false;
        },
      });
    }
  }
}
