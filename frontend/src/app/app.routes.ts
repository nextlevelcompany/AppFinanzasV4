import { Routes } from '@angular/router';
import { DashboardComponent } from './components/dashboard/dashboard';
import { CuentasComponent } from './components/cuentas/cuentas';
import { TransaccionesComponent } from './components/transacciones/transacciones';
import { CategoriasComponent } from './components/categorias/categorias';
import { LoginComponent } from './components/login/login';
import { NoEncontradoComponent } from './components/no-encontrado/no-encontrado';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'dashboard',
    pathMatch: 'full'
  },
  {
    path: 'dashboard',
    component: DashboardComponent,
    title: 'AppFinanzas - Resumen Financiero'
  },
  {
    path: 'cuentas',
    component: CuentasComponent,
    title: 'AppFinanzas - Gestión de Cuentas'
  },
  {
    path: 'transacciones',
    component: TransaccionesComponent,
    title: 'AppFinanzas - Gestión de Transacciones'
  },
  {
    path: 'categorias',
    component: CategoriasComponent,
    title: 'AppFinanzas - Gestión de Categorías'
  },
  {
    path: 'login',
    component: LoginComponent,
    title: 'AppFinanzas - Iniciar Sesión / Registro'
  },
  {
    path: '**',
    component: NoEncontradoComponent,
    title: 'Página no encontrada'
  }
];
