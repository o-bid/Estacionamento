import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';

import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { ReactiveFormsModule } from '@angular/forms';

import { ReserveSpotComponent } from './reserve-spot/reserve-spot.component';

@NgModule({
  imports: [
    BrowserModule,
    HttpClientModule,
    ReactiveFormsModule,
    ReserveSpotComponent
  ],
  bootstrap: [ReserveSpotComponent]
})
export class AppModule {}

