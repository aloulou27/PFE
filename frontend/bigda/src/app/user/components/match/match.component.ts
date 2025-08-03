import { Component, OnInit } from '@angular/core';
import { MatchService } from 'src/app/services/match.service';
import { UserService } from 'src/app/services/user.service';
import Swal from 'sweetalert2';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { EquipeService } from 'src/app/services/equipe.service';
import { environment } from 'src/environments/environment';

@Component({
  selector: 'app-match',
  templateUrl: './match.component.html',
  styleUrls: ['./match.component.css']
})
export class MatchComponent implements OnInit {
  matchs: any[] = [];
  filteredMatchs: any[] = [];
  private baseUrl = `${environment.apiBaseUrl}`;

  userEquipes: any[] = [];
  selectedEquipeId = '';
  opponentEquipeId = '';
  matchLocation = 'home';
  urlStream: string = '';
  dateMatch: string = ''; // 🆕 Ajout pour date

  viewMode: 'grid' | 'list' = 'grid';

  filters = {
    equipe: '',
    statut: '',
    date: ''
  };

  constructor(
    private matchService: MatchService,
    private userService: UserService,
    private equipeService: EquipeService,
    private router: Router,
    private http: HttpClient 
  ) {}

  ngOnInit(): void {
    const userId = this.userService.getUserId();
    if (userId) {
      this.matchService.getMatchesByUser(userId).subscribe({
        next: (data) => {
          this.matchs = data;
          this.filteredMatchs = data;
          this.sortMatchsByDateDesc(); // 👉 Appliquer le tri ici

        },
        error: (err) => console.error('Erreur lors du chargement des matchs', err)
      });
    }
    if (userId) {
      this.equipeService.getEquipesByUser(userId).subscribe({
        next: (res) => {
          this.userEquipes = res;
        },
        error: (err) => {
          console.error('Erreur lors du chargement des équipes :', err);
        }
      });
    }
  }

  setView(mode: 'grid' | 'list') {
    this.viewMode = mode;
  }
  sortMatchsByDateDesc(): void {
    this.matchs.sort((a, b) => new Date(b.dateMatch).getTime() - new Date(a.dateMatch).getTime());
    this.filteredMatchs = [...this.matchs]; // Appliquer le tri aussi aux filtrés
  }


  applyFilters(): void {
    this.filteredMatchs = this.matchs.filter(match => {
      const nomLocale = match.equipeLocale?.nom?.toLowerCase() || '';
      const nomVisiteur = match.equipeVisiteur?.nom?.toLowerCase() || '';
      const statut = this.getEtatMatch(match).toLowerCase();
      const date = match.dateMatch?.substring(0, 10); // yyyy-MM-dd

      return (
        (!this.filters.equipe || nomLocale.includes(this.filters.equipe.toLowerCase()) || nomVisiteur.includes(this.filters.equipe.toLowerCase())) &&
        (!this.filters.statut || statut.includes(this.filters.statut.toLowerCase())) &&
        (!this.filters.date || date === this.filters.date)
      );
    });
  }

  resetFilters(): void {
    this.filters = { equipe: '', statut: '', date: '' };
    this.filteredMatchs = [...this.matchs];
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
    (event.target as HTMLImageElement).src = 'assets/img/account/collection01.avif';
  }

  getEtatMatch(match: any): string {
    const now = new Date().getTime();
    const dateMatch = new Date(match.dateMatch).getTime();

    if (match.statut === 'TERMINE') return 'TERMINE';
    if (dateMatch > now) return 'A_VENIR';
    if (dateMatch <= now && match.statut === 'EN_COURS') return 'EN_COURS';
    return 'INCONNU';
  }

  submitMatch(): void {
    const userId = this.userService.getUserId();

    if (!userId || !this.selectedEquipeId || !this.opponentEquipeId || !this.urlStream || !this.dateMatch) {
      Swal.fire({
        icon: 'error',
        title: 'Erreur',
        text: 'Veuillez remplir tous les champs requis.',
      });
      return;
    }

    const matchData = {
      equipeLocale: { id: this.selectedEquipeId },
      equipeVisiteur: { id: this.opponentEquipeId },
      matchLocation: this.matchLocation.toUpperCase(),
      urlStream: this.urlStream,
      dateMatch: new Date(this.dateMatch) // 🆕 Conversion de la date
    };

    this.matchService.createMatch(matchData, userId).subscribe({
      next: (res) => {
        Swal.fire({
          icon: 'success',
          title: 'Match créé avec succès',
          text: `Redirection vers le stream...`,
          timer: 1500,
          showConfirmButton: false
        });

        if (res.urlStream) {
          this.http.get(res.urlStream).subscribe({
            next: () => console.log('Stream démarré.'),
            error: (err) => console.warn('Erreur démarrage stream:', err)
          });
        }

        this.router.navigate(['/Matchs']);
      },
      error: (err) => {
        console.error('Erreur lors de la création du match:', err);
        Swal.fire({
          icon: 'error',
          title: 'Erreur',
          text: 'Une erreur est survenue lors de la création du match.',
        });
      }
    });
  }
}
