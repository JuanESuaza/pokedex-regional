import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { Lista } from './pages/lista/lista';
import { Detalle } from './pages/detalle/detalle';
import { Formulario } from './pages/formulario/formulario';

const routes: Routes = [
  { path: '', component: Lista },
  // 'nuevo' va antes de ':id' para que no se confunda con un número
  { path: 'pokemon/nuevo', component: Formulario },
  { path: 'pokemon/:id/editar', component: Formulario },
  { path: 'pokemon/:id', component: Detalle },
  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { scrollPositionRestoration: 'top' })],
  exports: [RouterModule]
})
export class AppRoutingModule { }
