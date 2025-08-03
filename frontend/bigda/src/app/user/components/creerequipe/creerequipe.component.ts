import { Component } from '@angular/core';
import { EquipeService } from 'src/app/services/equipe.service';
import { UserService } from 'src/app/services/user.service';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-creerequipe',
  templateUrl: './creerequipe.component.html',
  styleUrls: ['./creerequipe.component.css'],
})
export class CreerequipeComponent {
  nom = '';
  categorie = '';
  dateCreation = '';
  logo: File | null = null;
  maillotDomicile: File | null = null;
  maillotExterieur: File | null = null;
  categorieAutre: string = '';

  constructor(
    private equipeService: EquipeService,
    private userService: UserService
  ) {}

  onFileChange(event: any, field: string): void {
    const file = event.target.files[0];
    if (!file) return;

    switch (field) {
      case 'logo':
        this.logo = file;
        break;
      case 'maillotDomicile':
        this.maillotDomicile = file;
        break;
      case 'maillotExterieur':
        this.maillotExterieur = file;
        break;
    }
  }

  onSubmit(): void {
    const userId = this.userService.getUserId();
    if (!userId) {
      Swal.fire('Erreur', 'Utilisateur non connecté.', 'error');
      return;
    }

    if (!this.logo || !this.maillotDomicile || !this.maillotExterieur) {
      Swal.fire(
        'Erreur',
        'Veuillez sélectionner tous les fichiers requis.',
        'error'
      );
      return;
    }

    const equipe = {
      nom: this.nom,
      categorie: this.categorie,
      dateCreation: new Date(this.dateCreation).toISOString(),
    };

    const formData = new FormData();

    // Force application/json pour le JSON dans une Blob
    formData.append(
      'equipe',
      new Blob([JSON.stringify(equipe)], { type: 'application/json' })
    );

    // Inclure les fichiers avec leur nom explicite
    formData.append('logo', this.logo, this.logo.name);
    formData.append(
      'maillotDomicile',
      this.maillotDomicile,
      this.maillotDomicile.name
    );
    formData.append(
      'maillotExterieur',
      this.maillotExterieur,
      this.maillotExterieur.name
    );

    this.equipeService.createEquipe(userId, formData).subscribe({
      next: () => {
        Swal.fire('Succès', "L'équipe a été créée avec succès.", 'success');
        this.nom = '';
        this.categorie = '';
        this.dateCreation = '';
        this.logo = null;
        this.maillotDomicile = null;
        this.maillotExterieur = null;
      },
      error: (err) => {
        console.error('Erreur lors de la création de l’équipe :', err);
        Swal.fire('Erreur', "Impossible de créer l'équipe.", 'error');
      },
    });
  }
}
