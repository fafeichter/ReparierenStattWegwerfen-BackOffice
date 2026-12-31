import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { DeviceControllerService } from '@api/device';
import { NAV_ITEM } from '../../../../../testing/card';
import { writableResource } from '../../../../../testing/writable-resource';
import { Device } from './device';

describe('Device', () => {
  const resource = writableResource<Record<string, unknown>>(undefined);

  function create(device: Record<string, unknown> | undefined) {
    resource.value.set(device);
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: DeviceControllerService,
          useValue: { getDeviceBaseDetailsResource: vi.fn(() => resource) },
        },
      ],
    });
    TestBed.overrideComponent(Device, { set: { template: '', imports: [] } });
    const fixture = TestBed.createComponent(Device);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    return fixture.componentInstance;
  }

  it('exposes the loaded device', () => {
    expect(create({ deviceId: 7 }).device()).toEqual({ deviceId: 7 });
  });

  it('has no device before it is loaded', () => {
    expect(create(undefined).device()).toBeUndefined();
  });

  it('starts with the status of the loaded device', () => {
    const component = create({ deviceId: 7, status: { id: 3, name: 'In repair' } });

    expect(component.status()).toEqual({ id: 3, name: 'In repair' });
  });

  it('takes over a status changed by the status component', () => {
    const component = create({ deviceId: 7, status: { id: 3, name: 'In repair' } });

    component.status.set({ id: 8, name: 'Archived' });

    expect(component.status()).toEqual({ id: 8, name: 'Archived' });
  });
});
