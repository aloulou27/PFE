import { Component, AfterViewInit, OnInit } from '@angular/core';
import Swiper from 'swiper';
import { Navigation, Pagination } from 'swiper/modules';
import { OfferService, Offer } from 'src/app/services/offer.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-tarifs',
  templateUrl: './tarifs.component.html',
  styleUrls: ['./tarifs.component.css']
})
export class TarifsComponent implements OnInit, AfterViewInit {
  isAnnual = false;
  offers: Offer[] = [];

  constructor(private offerService: OfferService ,private router: Router) {}

  ngOnInit(): void {
    this.offerService.getAllOffers().subscribe({
      next: (data) => {
        this.offers = data;
      },
      error: (err) => {
        console.error('Erreur lors du chargement des offres', err);
      }
    });
  }

  ngAfterViewInit(): void {
    new Swiper('.swiper', {
      modules: [Navigation, Pagination],
      spaceBetween: 30,
      loop: true,
      pagination: {
        el: '#stepsPagination',
        type: 'fraction',
      },
      navigation: {
        prevEl: '#prev-screen',
        nextEl: '#next-screen',
      }
    });
  }

  togglePricing(): void {
    this.isAnnual = !this.isAnnual;
  }

  subscribeToOffer(idOffre: number): void {
    localStorage.setItem('offreSelectionnee', idOffre.toString());
    this.router.navigate(['/signup']);
  }


}
