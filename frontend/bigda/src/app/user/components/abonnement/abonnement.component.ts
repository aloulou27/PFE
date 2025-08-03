import { Component, OnInit } from '@angular/core';
import { AbonnementService } from 'src/app/services/abonnement.service';
import { OfferService, Offer } from 'src/app/services/offer.service';
import { UserService } from 'src/app/services/user.service';

@Component({
  selector: 'app-abonnement',
  templateUrl: './abonnement.component.html',
  styleUrls: ['./abonnement.component.css']
})
export class AbonnementComponent implements OnInit {

  abonnement: any;
  offresDisponibles: Offer[] = [];
  selectedOffreId: number | null = null;
  error: string = '';

  constructor(
    private abonnementService: AbonnementService,
    private offerService: OfferService,
    private userService: UserService
  ) {}

  ngOnInit(): void {
    const idUtilisateur = this.userService.getUserId();
    if (idUtilisateur) {
      this.chargerAbonnement(idUtilisateur);
      this.chargerOffresDisponibles();
    } else {
      this.error = "Impossible de récupérer l'utilisateur connecté.";
    }
  }

  chargerAbonnement(idUtilisateur: string): void {
    this.abonnementService.getAbonnementDetails(idUtilisateur).subscribe({
      next: data => this.abonnement = data,
      error: err => {
        this.error = "Aucun abonnement trouvé ou erreur serveur.";
        console.error(err);
      }
    });
  }

  chargerOffresDisponibles(): void {
    this.offerService.getAllOffers().subscribe({
      next: data => {
        this.offresDisponibles = data.filter(offre =>
          offre.nom && offre.nom.toLowerCase() !== 'trail version'
        );
        console.log('Offres disponibles : ', this.offresDisponibles);
      },
      error: err => {
        console.error('Erreur chargement des offres', err);
      }
    });
  }

  renouvelerOuSouscrireAbonnement(): void {
    const idUtilisateur = this.userService.getUserId();
    if (!idUtilisateur) {
      alert("Utilisateur introuvable.");
      return;
    }
    if (!this.selectedOffreId) {
      alert("Veuillez sélectionner une offre.");
      return;
    }

    const typeAbonnement = this.abonnement ? 'RENOUVELLEMENT' : 'PREMIER_ABONNEMENT';

    const abonnementRequest = {
      idUtilisateur,
      idOffre: this.selectedOffreId,
      typeAbonnement
    };

    this.abonnementService.createAbonnement(abonnementRequest).subscribe({
      next: data => {
        alert('Abonnement effectué avec succès !');
        this.abonnement = data;
      },
      error: err => {
        console.error('Erreur lors de la création d’abonnement', err);
        alert(err.error?.message || 'Erreur lors de l’abonnement.');
      }
    });
  }
}
