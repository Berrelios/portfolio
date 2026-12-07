import { Routes } from '@angular/router';
import { TableauComponent } from './tableau.component';
import { ClientsComponent } from './clients.component';
import { ClientFormComponent } from './client-form.component';
import { ClientDetailComponent } from './client-detail.component';
import { OperationsComponent } from './operations.component';

export const routes: Routes = [
  { path: '', component: TableauComponent },
  { path: 'clients', component: ClientsComponent },
  { path: 'clients/nouveau', component: ClientFormComponent },
  { path: 'clients/:id', component: ClientDetailComponent },
  { path: 'guichet', component: OperationsComponent },
  { path: '**', redirectTo: '' }
];
