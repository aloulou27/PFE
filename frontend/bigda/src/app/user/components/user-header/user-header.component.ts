import { Component, OnInit } from '@angular/core';
import { ThemeService } from 'src/app/services/theme.service';
import { UserService } from 'src/app/services/user.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-user-header',
  templateUrl: './user-header.component.html',
  styleUrls: ['./user-header.component.css']
})
export class UserHeaderComponent implements OnInit {
  isDarkMode: boolean = false;
  isAuthenticated: boolean = false;
  isNavbarOpen: boolean = false; // 👈 variable for mobile version

  constructor(
    private themeService: ThemeService,
    private userService: UserService,
    private translate: TranslateService
  ) {
    // Initialisation de la langue
    const savedLang = localStorage.getItem('lang') || 'fr';
    this.translate.setDefaultLang('fr');
    this.translate.use(savedLang);

    // Initialisation du thème
    this.isDarkMode = localStorage.getItem('app-theme') === 'dark';
  }

  ngOnInit(): void {
    // Abonnement à l’état d’authentification
    this.userService.isAuthenticated$.subscribe(status => {
      this.isAuthenticated = status;
    });
  }

  toggleTheme(): void {
    this.isDarkMode = !this.isDarkMode;
    this.themeService.toggleTheme();
  }

  logout(): void {
    this.userService.logout();
  }

  switchLang(lang: string): void {
    this.translate.use(lang); // Change la langue active
    localStorage.setItem('lang', lang); // Enregistre la langue sélectionnée dans localStorage
  }
  // 👇 method to open/close menu mobile
  toggleNavbar(): void {
    this.isNavbarOpen = !this.isNavbarOpen;
  }
  // 👇 auto close menu if click on link
  closeNavbar(): void {
    this.isNavbarOpen = false;
  }
}
