import { Routes } from '@angular/router';
import { DeviceDetail, deviceTitle } from './device-detail/device-detail';
import { Devices } from './devices-list/devices';

export const DEVICE_ROUTES: Routes = [
  {
    path: '',
    component: Devices,
  },
  {
    path: ':deviceId',
    component: DeviceDetail,
    data: { title: deviceTitle },
  },
];
