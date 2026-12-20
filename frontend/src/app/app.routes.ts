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
        loadComponent: () => import('./dashboard/dashboard').then((module) => module.Dashboard),
      },
      {
        path: 'devices',
        data: { title: 'Devices' },
        loadChildren: () =>
          import('./domain/device/device.routes').then((module) => module.DEVICE_ROUTES),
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
        loadChildren: () =>
          import('./domain/model/model.routes').then((module) => module.MODEL_ROUTES),
      },
      {
        path: 'systeminfo',
        data: { title: 'System Info' },
        loadComponent: () =>
          import('./system-info/system-info').then((module) => module.SystemInfo),
      },
    ],
  },
];
