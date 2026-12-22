import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, convertToParamMap } from '@angular/router';
import { DeviceControllerService } from '@api/device';
import { firstValueFrom, Observable, of } from 'rxjs';
import { DeviceDetail, deviceTitle } from './device-detail';

describe('DeviceDetail', () => {
  function create(deviceId: string) {
    TestBed.overrideComponent(DeviceDetail, { set: { template: '', imports: [] } });
    const fixture = TestBed.createComponent(DeviceDetail);
    fixture.componentRef.setInput('deviceId', deviceId);
    fixture.detectChanges();

    return fixture.componentInstance;
  }

  it('reads the device id as number', () => {
    expect(create('42').deviceId()).toBe(42);
  });

  it('lists the cards of the page in order', () => {
    const ids = create('42').navItems.map((item) => item.id);

    expect(ids).toEqual(['device', 'notes', 'repair', 'buying', 'selling', 'activity']);
  });
});

describe('deviceTitle', () => {
  it('combines the id and the model name', async () => {
    const getDeviceBaseDetails = vi.fn(() => of({ model: { name: 'iPad Pro' } }));
    TestBed.configureTestingModule({
      providers: [{ provide: DeviceControllerService, useValue: { getDeviceBaseDetails } }],
    });
    const route = { paramMap: convertToParamMap({ deviceId: '9' }) } as ActivatedRouteSnapshot;

    const title = await TestBed.runInInjectionContext(() =>
      firstValueFrom(deviceTitle(route) as Observable<string>),
    );

    expect(getDeviceBaseDetails).toHaveBeenCalledWith(9);
    expect(title).toBe('#9 - iPad Pro');
  });
});
