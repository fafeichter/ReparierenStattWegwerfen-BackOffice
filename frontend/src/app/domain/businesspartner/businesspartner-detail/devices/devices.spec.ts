import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { DeviceBusinessPartnerControllerService } from '@api/device';
import { NAV_ITEM, textOf } from '../../../../../testing/card';
import { fakeResource } from '../../../../../testing/fake-resource';
import { Devices } from './devices';

describe('Devices of a business partner', () => {
  function create(devices: unknown) {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: DeviceBusinessPartnerControllerService,
          useValue: {
            getDevicesOfBusinessPartnerResource: vi.fn(() => fakeResource(devices)),
          },
        },
      ],
    });
    const fixture = TestBed.createComponent(Devices);
    fixture.componentRef.setInput('businessPartnerId', 4);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    return fixture;
  }

  it('links the sold and the bought devices', () => {
    const fixture = create({
      soldDevices: [{ id: 1, name: 'MacBook Air' }],
      boughtDevices: [{ id: 2, name: 'iPad Pro' }],
    });

    const links = Array.from(fixture.nativeElement.querySelectorAll('a')) as HTMLAnchorElement[];
    expect(links.map((link) => link.getAttribute('href'))).toEqual(['/devices/1', '/devices/2']);
    expect(textOf(fixture)).toContain('MacBook Air');
    expect(textOf(fixture)).toContain('iPad Pro');
  });

  it('shows a dash for each empty list', () => {
    const fixture = create({ soldDevices: [], boughtDevices: [] });

    expect(fixture.nativeElement.querySelectorAll('a')).toHaveLength(0);
    expect(textOf(fixture)).toContain('Seller -');
    expect(textOf(fixture)).toContain('Buyer -');
  });
});
