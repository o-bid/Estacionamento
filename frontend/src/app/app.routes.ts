import { Routes } from '@angular/router';
import { ParkingLotComponent } from './features/parking-lot/parking-lot.component';

export const routes: Routes = [
  { path: '', component: ParkingLotComponent },
  { path: '**', redirectTo: '' },
];
