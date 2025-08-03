import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { UserRoutingModule } from './user-routing.module';
import { UserComponent } from './user.component';
import { UserHeaderComponent } from './components/user-header/user-header.component';
import { UserFooterComponent } from './components/user-footer/user-footer.component';
import { UserHomeComponent } from './components/user-home/user-home.component';
import { SigninComponent } from './components/signin/signin.component';
import { SignupComponent } from './components/signup/signup.component';
import { AboutComponent } from './components/about/about.component';
import { ContactComponent } from './components/contact/contact.component';
import { HttpClientModule } from '@angular/common/http';
import { ReactiveFormsModule, FormsModule } from '@angular/forms';
import { PageserviceComponent } from './components/pageservice/pageservice.component';
import { TarifsComponent } from './components/tarifs/tarifs.component';
import { ProfileComponent } from './components/profile/profile.component';
import { ForgotpasswordComponent } from './components/forgotpassword/forgotpassword.component';
import { TranslateModule } from '@ngx-translate/core';
import { SidebarComponent } from './components/sidebar/sidebar.component';
import { MatchComponent } from './components/match/match.component';
import { EquipeComponent } from './components/equipe/equipe.component';
import { SecurityComponent } from './components/security/security.component';
import { EditequipeComponent } from './components/editequipe/editequipe.component';
import { CreerequipeComponent } from './components/creerequipe/creerequipe.component';
import { StreamComponent } from './components/stream/stream.component';
import { DashboardmatchComponent } from './components/dashboardmatch/dashboardmatch.component';
import { AbonnementComponent } from './components/abonnement/abonnement.component';


@NgModule({
  declarations: [
    UserComponent,
    UserHeaderComponent,
    UserFooterComponent,
    UserHomeComponent,
    SigninComponent,
    SignupComponent,
    AboutComponent,
    ContactComponent,
    PageserviceComponent,
    TarifsComponent,
    ProfileComponent,
    ForgotpasswordComponent,
    SidebarComponent,
    MatchComponent,
    EquipeComponent,
    SecurityComponent,
    EditequipeComponent,
    CreerequipeComponent,
    StreamComponent,
    DashboardmatchComponent,
    AbonnementComponent,
  ],
  imports: [CommonModule, UserRoutingModule, HttpClientModule, FormsModule, ReactiveFormsModule,TranslateModule],
})
export class UserModule {}
