import { Routes } from '@angular/router';
import { AutoLoginPartialRoutesGuard } from 'angular-auth-oidc-client';

export const routes: Routes = [
  {
    path: '',
    canActivateChild: [AutoLoginPartialRoutesGuard],
    data: { title: 'Dashboard' },
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full',
      },
      {
        path: 'dashboard',
        loadComponent: () => import('./dashboard/dashboard').then((m) => m.Dashboard),
      },
      {
        path: 'devices',
        data: { title: 'Devices' },
        loadChildren: () => import('./domain/device/device.routes').then((m) => m.DEVICE_ROUTES),
      },
      {
        path: 'businesspartners',
        data: { title: 'Business Partners' },
        loadChildren: () =>
          import('./domain/businesspartner/businesspartner.routes').then(
            (m) => m.BUSINESS_PARTNER_ROUTES,
          ),
      },
      {
        path: 'models',
        data: { title: 'Models' },
        loadChildren: () => import('./domain/model/model.routes').then((m) => m.MODEL_ROUTES),
      },
      {
        path: 'systeminfo',
        data: { title: 'System Info' },
        loadComponent: () => import('./system-info/system-info').then((m) => m.SystemInfo),
      },
    ],
  },
];
