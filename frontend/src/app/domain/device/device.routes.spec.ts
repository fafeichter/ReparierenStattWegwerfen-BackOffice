import { DeviceDetail } from './device-detail/device-detail';
import { Devices } from './devices-list/devices';
import { DEVICE_ROUTES } from './device.routes';

describe('DEVICE_ROUTES', () => {
  it('lists the devices at the root', () => {
    expect(DEVICE_ROUTES.find((route) => route.path === '')?.component).toBe(Devices);
  });

  it('shows the detail page of a device with a title', () => {
    const route = DEVICE_ROUTES.find((entry) => entry.path === ':deviceId');

    expect(route?.component).toBe(DeviceDetail);
    expect(typeof route?.data?.['title']).toBe('function');
  });
});
