import { Routes } from '@angular/router';
import { AuthGuard } from './core/guards/auth.guard';
import { LoginComponent } from './features/auth/login/login.component';
import { RegisterComponent } from './features/auth/register/register.component';
import { OrdersListComponent } from './features/orders/list/orders-list.component';
import { ProductsListComponent } from './features/products/list/products-list.component';
import { MainMenuComponent } from './shared/components/main-menu/main-menu.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  {
    path: '',
    component: MainMenuComponent,
    canActivate: [AuthGuard],
    children: [
      { path: 'products', component: ProductsListComponent },
      { path: 'orders', component: OrdersListComponent },
      { path: '', redirectTo: 'orders', pathMatch: 'full' },
    ],
  },
];
