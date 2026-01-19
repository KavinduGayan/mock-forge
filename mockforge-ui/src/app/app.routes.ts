import { Routes } from '@angular/router';
import { EndpointListComponent } from './components/endpoint-list/endpoint-list.component';
import { EndpointFormComponent } from './components/endpoint-form/endpoint-form.component';

export const routes: Routes = [
  { path: 'endpoints', component: EndpointListComponent },
  { path: 'endpoints/new', component: EndpointFormComponent },
  { path: 'endpoints/edit/:id', component: EndpointFormComponent },
  { path: '', redirectTo: 'endpoints', pathMatch: 'full' },
  { path: '**', redirectTo: 'endpoints' }
];
