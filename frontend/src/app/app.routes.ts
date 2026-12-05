import { Routes } from '@angular/router';
import { MedicamentosComponent } from './components/medicamentos/medicamentos.component';
import { VencidosComponent } from './components/vencidos/vencidos.component';

export const routes: Routes = [
  { path: '', redirectTo: 'medicamentos', pathMatch: 'full' },
  { path: 'medicamentos', component: MedicamentosComponent },
  { path: 'vencidos', component: VencidosComponent },
  { path: '**', redirectTo: 'medicamentos' }
];
