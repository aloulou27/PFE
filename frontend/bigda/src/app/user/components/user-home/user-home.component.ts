import { Component, AfterViewInit } from '@angular/core';
import Swiper from 'swiper';
import { Navigation, Pagination, Autoplay } from 'swiper/modules'; // Importation des modules nécessaires

@Component({
  selector: 'app-user-home',
  templateUrl: './user-home.component.html',
  styleUrls: ['./user-home.component.css'],
})
export class UserHomeComponent implements AfterViewInit {

  ngAfterViewInit(): void {
    // Initialisation de Swiper avec les modules nécessaires
    new Swiper('.swiper', {
      modules: [Navigation, Pagination, Autoplay], // Ajouter les modules Navigation, Pagination et Autoplay
      loop: true, // Permet un défilement infini
      navigation: {
        nextEl: '#hero-next', // Bouton suivant
        prevEl: '#hero-prev', // Bouton précédent
      },
      pagination: {
        el: '.swiper-pagination', // Élément de pagination
        clickable: true, // Rendre les éléments de pagination cliquables
      },
      autoplay: {
        delay: 5000, // Délai entre chaque slide (5 secondes)
        disableOnInteraction: false, // Permet de continuer l'auto-play même après interaction de l'utilisateur
      },
    });
  }
}
