import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AboutComponent } from './components/about/about.component';
import { ContactComponent } from './components/contact/contact.component';
import { PageserviceComponent } from './components/pageservice/pageservice.component';
import { ProfileComponent } from './components/profile/profile.component';
import { SigninComponent } from './components/signin/signin.component';
import { SignupComponent } from './components/signup/signup.component';
import { TarifsComponent } from './components/tarifs/tarifs.component';
import { UserHomeComponent } from './components/user-home/user-home.component';
import { ForgotpasswordComponent } from './components/forgotpassword/forgotpassword.component';
import { UserComponent } from './user.component';
import { MatchComponent } from './components/match/match.component';
import { EquipeComponent } from './components/equipe/equipe.component';
import { EditequipeComponent } from './components/editequipe/editequipe.component';
import { SecurityComponent } from './components/security/security.component';
import { CreerequipeComponent } from './components/creerequipe/creerequipe.component';
import { StreamComponent } from './components/stream/stream.component';
import { DashboardmatchComponent } from './components/dashboardmatch/dashboardmatch.component';
import { LoaderResolver } from '../core/loader.resolver';
import { AbonnementComponent } from './components/abonnement/abonnement.component';

const routes: Routes = [
  {
    path: '',
    component: UserComponent,
    children: [
      { path: '', component: UserHomeComponent, resolve: { loading: LoaderResolver } },
      { path: 'signin', component: SigninComponent, resolve: { loading: LoaderResolver } },
      { path: 'signup', component: SignupComponent, resolve: { loading: LoaderResolver } },
      { path: 'aboutus', component: AboutComponent, resolve: { loading: LoaderResolver } },
      { path: 'contact', component: ContactComponent, resolve: { loading: LoaderResolver } },
      { path: 'services', component: PageserviceComponent, resolve: { loading: LoaderResolver } },
      { path: 'Tarifs', component: TarifsComponent, resolve: { loading: LoaderResolver } },
      { path: 'Account', component: ProfileComponent, resolve: { loading: LoaderResolver } },
      { path: 'forgotpassword', component: ForgotpasswordComponent, resolve: { loading: LoaderResolver } },
      { path: 'Matchs', component: MatchComponent, resolve: { loading: LoaderResolver } },
      { path: 'equipes', component: EquipeComponent, resolve: { loading: LoaderResolver } },
      { path: 'Edite', component: EditequipeComponent, resolve: { loading: LoaderResolver } },
      { path: 'Security', component: SecurityComponent, resolve: { loading: LoaderResolver } },
      { path: 'creation_equipe', component: CreerequipeComponent, resolve: { loading: LoaderResolver } },
      { path: 'stream/:id', component: StreamComponent, resolve: { loading: LoaderResolver } },
      { path: 'live_match', component: DashboardmatchComponent, resolve: { loading: LoaderResolver } },
      { path: 'abonnement', component: AbonnementComponent, resolve: { loading: LoaderResolver } }

    ],
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class UserRoutingModule {}
