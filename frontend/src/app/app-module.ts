import { NgModule, provideBrowserGlobalErrorListeners } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { FormsModule } from '@angular/forms';
import { provideHttpClient } from '@angular/common/http';

import { AppRoutingModule } from './app-routing-module';
import { App } from './app';
import { Lista } from './pages/lista/lista';
import { Detalle } from './pages/detalle/detalle';
import { TarjetaPokemon } from './components/tarjeta-pokemon/tarjeta-pokemon';
import { ModalConfirmacion } from './components/modal-confirmacion/modal-confirmacion';
import { Formulario } from './pages/formulario/formulario';

@NgModule({
  declarations: [
    App,
    Lista,
    Detalle,
    TarjetaPokemon,
    ModalConfirmacion,
    Formulario
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    FormsModule
  ],
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideHttpClient()
  ],
  bootstrap: [App]
})
export class AppModule { }
