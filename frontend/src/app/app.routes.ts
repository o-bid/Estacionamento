import { Routes } from '@angular/router';
import { ReserveSpotComponent } from './reserve-spot/reserve-spot.component';

export const routes: Routes = [
  { path: '', component: ReserveSpotComponent },
  { path: '**', redirectTo: '' },
];
