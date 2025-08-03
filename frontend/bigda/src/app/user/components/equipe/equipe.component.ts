import { Component, OnInit } from '@angular/core';
import { EquipeService } from 'src/app/services/equipe.service';
import { UserService } from 'src/app/services/user.service';
import Swal from 'sweetalert2';
import * as bootstrap from 'bootstrap';
import { environment } from 'src/environments/environment';

@Component({
  selector: 'app-equipe',
  templateUrl: './equipe.component.html',
  styleUrls: ['./equipe.component.css'],
})
export class EquipeComponent implements OnInit {
  equipes: any[] = [];
  successMessage: string | null = null;
  selectedEquipe: any = {};
  categorieAutreUpdate: string = '';
  private baseUrl = `${environment.apiBaseUrl}`;

  // Champs pour la création d'équipe
  nom = '';
  categorie = '';
  dateCreation = '';
  logo: File | null = null;
  maillotDomicile: File | null = null;
  maillotExterieur: File | null = null;
  categorieAutre: string = '';

  constructor(
    private equipeService: EquipeService,
    private userService: UserService ,

  ) {}

  ngOnInit(): void {
    this.loadEquipes();
  }

  loadEquipes(): void {
    const userId = this.userService.getDecodedToken()?.sub;
    if (userId) {
      this.equipeService.getEquipesByUser(userId).subscribe({
        next: (data) => (this.equipes = data),
        error: (err) => console.error('Erreur lors du chargement :', err),
      });
    }
  }

  getFullLogoUrl(logoPath: string | null | undefined): string {
    if (!logoPath || logoPath.trim() === '' || logoPath === 'NULL') {
      return 'assets/img/account/collection01.avif';
    }
    return logoPath.startsWith('http')
      ? logoPath
      : `${this.baseUrl}/equipe${logoPath}`;
    }


  onImageError(event: Event): void {
    (event.target as HTMLImageElement).src =
      'assets/img/account/collection01.avif';
  }

  confirmDelete(equipeId: number, equipeNom: string): void {
    if (window.confirm(`Supprimer l'équipe "${equipeNom}" ?`)) {
      this.equipeService.deleteEquipe(equipeId).subscribe({
        next: () => {
          this.equipes = this.equipes.filter((e) => e.id !== equipeId);
          this.successMessage = `✅ L'équipe "${equipeNom}" a été supprimée.`;
          setTimeout(() => (this.successMessage = null), 3000);
        },
        error: (err) => {
          console.error('Erreur suppression :', err);
          alert('Erreur lors de la suppression.');
        },
      });
    }
  }

  openUpdateModal(equipe: any): void {
    this.selectedEquipe = { ...equipe };
    const modalEl = document.getElementById('updateEquipeModal');
    if (modalEl) {
      const modal = new bootstrap.Modal(modalEl);
      modal.show();
    }
  }

  submitUpdate(): void {
    this.equipeService
      .updateEquipe(this.selectedEquipe.id, this.selectedEquipe)
      .subscribe({
        next: () => {
          const index = this.equipes.findIndex(
            (e) => e.id === this.selectedEquipe.id
          );
          if (index !== -1) this.equipes[index] = { ...this.selectedEquipe };

          const modalEl = document.getElementById('updateEquipeModal');
          if (modalEl) {
            const modal = bootstrap.Modal.getInstance(modalEl);
            modal?.hide();
          }

          this.successMessage = `✅ L'équipe "${this.selectedEquipe.nom}" a été mise à jour.`;
          setTimeout(() => (this.successMessage = null), 3000);
        },
        error: (err) => {
          console.error('Erreur mise à jour :', err);
          alert('Erreur lors de la mise à jour.');
        },
      });
  }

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
    formData.append(
      'equipe',
      new Blob([JSON.stringify(equipe)], { type: 'application/json' })
    );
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
        this.loadEquipes();
      },
      error: (err) => {
        console.error('Erreur lors de la création de l’équipe :', err);
        Swal.fire('Erreur', "Impossible de créer l'équipe.", 'error');
      },
    });
  }
}
