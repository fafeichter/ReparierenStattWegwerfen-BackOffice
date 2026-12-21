import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { DeviceOfferedForSaleResponse, DeviceSearchControllerService } from '@api/device';
import { fakeResource } from '../../../../testing/fake-resource';
import { FakeStompService } from '../../../../testing/fake-stomp-service';
import { StompService } from '../../../websocket/stomp-service';
import { DevicesOfferedForSale } from './devices-offered-for-sale';

function device(deviceId: number, statusDate = '2026-12-01'): DeviceOfferedForSaleResponse {
  return {
    deviceId,
    statusDate,
    model: { id: 1, name: 'MacBook Pro' },
  } as DeviceOfferedForSaleResponse;
}

describe('DevicesOfferedForSale', () => {
  let fixture: ComponentFixture<DevicesOfferedForSale>;
  let stomp: FakeStompService;

  async function render(devices: DeviceOfferedForSaleResponse[]): Promise<void> {
    stomp = new FakeStompService();
    await TestBed.configureTestingModule({
      imports: [DevicesOfferedForSale],
      providers: [
        provideRouter([]),
        { provide: StompService, useValue: stomp },
        {
          provide: DeviceSearchControllerService,
          useValue: { getDevicesOfferedForSaleResource: () => fakeResource(devices) },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(DevicesOfferedForSale);
    fixture.detectChanges();
    await fixture.whenStable();
  }

  function shownIds(): string[] {
    return Array.from<HTMLElement>(fixture.nativeElement.querySelectorAll('clr-dg-row a')).map(
      (link) => link.textContent!.trim(),
    );
  }

  async function emit(destination: string, message: unknown): Promise<void> {
    stomp.emit(destination, message);
    fixture.detectChanges();
    await fixture.whenStable();
  }

  it('shows the devices of the initial request', async () => {
    await render([device(1), device(2)]);

    expect(shownIds()).toEqual(['#1', '#2']);
  });

  it('adds a pushed device in the right order', async () => {
    await render([device(1, '2026-12-01'), device(3, '2026-12-03')]);

    await emit('/topic/devices/offered-for-sale', device(2, '2026-12-02'));

    expect(shownIds()).toEqual(['#1', '#2', '#3']);
  });

  it('replaces the entry of a device that is pushed again', async () => {
    await render([device(1, '2026-12-01'), device(2, '2026-12-02')]);

    await emit('/topic/devices/offered-for-sale', device(1, '2026-12-05'));

    expect(shownIds()).toEqual(['#2', '#1']);
  });

  it('removes a device that is not offered for sale anymore', async () => {
    await render([device(1), device(2)]);

    await emit('/topic/devices/offered-for-sale!', 2);

    expect(shownIds()).toEqual(['#1']);
  });

  it('shows only the first ten rows until expanded', async () => {
    await render(Array.from({ length: 13 }, (_, index) => device(index + 1)));
    const toggle: HTMLButtonElement = fixture.nativeElement.querySelector('.toggle-rows');

    expect(shownIds()).toHaveLength(10);
    expect(toggle.textContent).toContain('Show 3 more');

    toggle.click();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(shownIds()).toHaveLength(13);
  });
});
