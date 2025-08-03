import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { EquipeService } from 'src/app/services/equipe.service';
import { MatchService } from 'src/app/services/match.service';
import { UserService } from 'src/app/services/user.service';
import Swal from 'sweetalert2';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-editequipe',
  templateUrl: './editequipe.component.html',
  styleUrls: ['./editequipe.component.css']
})
export class EditequipeComponent implements OnInit {
  userEquipes: any[] = [];
  selectedEquipeId = '';
  opponentEquipeId = '';
  matchLocation = 'home';
  urlStream: string = '';
  dateMatch: string = ''; // 🆕 Ajout pour date

  constructor(
    private equipeService: EquipeService,
    private matchService: MatchService,
    private userService: UserService,
    private router: Router,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    const userId = this.userService.getDecodedToken()?.sub;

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
