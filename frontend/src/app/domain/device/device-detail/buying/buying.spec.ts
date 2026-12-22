import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { DeviceBuyingControllerService } from '@api/device';
import { fakeResource } from '../../../../../testing/fake-resource';
import { NAV_ITEM, textOf } from '../../../../../testing/card';
import { Buying } from './buying';

describe('Buying', () => {
  function create(buying: unknown) {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: DeviceBuyingControllerService,
          useValue: { getDeviceBuyingDetailsResource: vi.fn(() => fakeResource(buying)) },
        },
      ],
    });
    const fixture = TestBed.createComponent(Buying);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    return fixture;
  }

  it('shows date, price, link and seller of the purchase', () => {
    const fixture = create({
      date: '2026-11-05',
      price: 199.9,
      url: 'https://example.org/ad/1',
      seller: { id: 4, name: 'Max Mustermann' },
    });

    expect(textOf(fixture)).toContain('Card Label');
    expect(textOf(fixture)).toContain('05.11.2026');
    expect(textOf(fixture)).toContain('€199.90');
    expect(textOf(fixture)).toContain('Max Mustermann');
    const links = Array.from(fixture.nativeElement.querySelectorAll('a')) as HTMLAnchorElement[];
    expect(links.map((link) => link.getAttribute('href'))).toContain('https://example.org/ad/1');
    expect(links.map((link) => link.getAttribute('href'))).toContain('/businesspartners/4');
  });

  it('exposes nothing while the purchase is not loaded', () => {
    const fixture = create(undefined);

    expect(fixture.componentInstance.deviceBuying()).toBeUndefined();
  });
});
