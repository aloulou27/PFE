import { Component } from '@angular/core';
import { UserService } from 'src/app/services/user.service';
import { Router } from '@angular/router'; // ✅ Assure-toi que ceci est bien présent

@Component({
  selector: 'app-sidebar',
  templateUrl: './sidebar.component.html',
  styleUrls: ['./sidebar.component.css']
})
export class SidebarComponent {
  userInfo: any;

  constructor(
    private userService: UserService,
    private router: Router
  ) {
    this.userInfo = this.userService.getDecodedToken(); // Récupère les données du token
  }

  ngOnInit() {
    console.log('userInfo:', this.userInfo);
    console.log('Full Image URL:', this.getFullImageUrl(this.userInfo?.imageUrl));
  }


  logout(): void {
    this.userService.logout(); // Suppression token/session
    this.router.navigate(['/login']); // Redirection vers la page login
  }

  onFileSelected(event: any): void {
    const file: File = event.target.files[0];
    const userId = this.userService.getUserId();
    if (!file || !userId) return;

    this.userService.uploadUserImage(userId, file).subscribe({
      next: (res) => {
        console.log('Image uploaded:', res.imageUrl);
        this.userInfo.imageUrl = res.imageUrl; // Optionnel : mets à jour l’UI
      },
      error: (err) => {
        console.error('Upload failed', err);
      }
    });
  }

  // getProfileImageUrl(): string {
  //   const imageUrl = this.userInfo?.imageUrl;
  //   if (!imageUrl) {
  //     return 'assets/img/avatar/default.jpg'; // image par défaut
  //   }

  //   // Si l’URL commence par http, on la retourne directement
  //   if (imageUrl.startsWith('http')) {
  //     return imageUrl;
  //   }

  //   // Sinon, on construit le lien complet via Gateway
  //   return `http://localhost:8222/user${imageUrl}`;
  // }
  onImageError(event: Event): void {
    (event.target as HTMLImageElement).src = 'assets/img/avatar/18.jpg';
  }

  getFullImageUrl(path: string | undefined): string {
    if (!path) return 'assets/img/avatar/18.jpg';
    return path.startsWith('http')
      ? path
      : `http://localhost:8081/auth${path}`;
  }






}
