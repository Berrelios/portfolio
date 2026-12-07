import { Routes } from '@angular/router';
import { TableauDeBordComponent } from './tableau-de-bord.component';
import { ElevesComponent } from './eleves.component';
import { EleveFormComponent } from './eleve-form.component';

export const routes: Routes = [
  { path: '', component: TableauDeBordComponent },
  { path: 'eleves', component: ElevesComponent },
  { path: 'eleves/nouveau', component: EleveFormComponent },
  { path: 'eleves/:id', component: EleveFormComponent },
  { path: '**', redirectTo: '' }
];
