import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { DeviceOrderedResponse, DeviceSearchControllerService } from '@api/device';
import { fakeResource } from '../../../../testing/fake-resource';
import { FakeStompService } from '../../../../testing/fake-stomp-service';
import { StompService } from '../../../websocket/stomp-service';
import { DevicesOrdered } from './devices-ordered';

function device(deviceId: number, buyingDate = '2026-12-01'): DeviceOrderedResponse {
  return {
    deviceId,
    buyingDate,
    statusDate: `${buyingDate}T10:00:00`,
    model: { id: 1, name: 'MacBook Pro' },
  } as DeviceOrderedResponse;
}

describe('DevicesOrdered', () => {
  let fixture: ComponentFixture<DevicesOrdered>;
  let stomp: FakeStompService;

  async function render(devices: DeviceOrderedResponse[]): Promise<void> {
    stomp = new FakeStompService();
    await TestBed.configureTestingModule({
      imports: [DevicesOrdered],
      providers: [
        provideRouter([]),
        { provide: StompService, useValue: stomp },
        {
          provide: DeviceSearchControllerService,
          useValue: {
            getDevicesOrderedResource: () => fakeResource({ totalCost: 779.89, devices }),
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(DevicesOrdered);
    fixture.detectChanges();
    await fixture.whenStable();
  }

  function shownIds(): string[] {
    return Array.from<HTMLElement>(fixture.nativeElement.querySelectorAll('clr-dg-row a')).map(
      (link) => link.textContent!.trim(),
    );
  }

  function header(): string {
    return (fixture.nativeElement.querySelector('app-device-list-header') as HTMLElement)
      .textContent!.replace(/\s+/g, ' ')
      .trim();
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

  it('shows number, buying dates and total cost in the header', async () => {
    await render([device(1, '2026-12-03'), device(2, '2026-12-01')]);

    expect(header()).toBe('2 Bestellt / gekauft 01.12.2026 – 03.12.2026 €779.89 Total cost');

    await emit('/topic/devices/ordered!', 2);
    await emit('/topic/devices/ordered/total-cost', 500.5);

    expect(header()).toBe('1 Bestellt / gekauft 03.12.2026 €500.50 Total cost');
  });

  it('adds a device pushed over the websocket in the right order', async () => {
    await render([device(1, '2026-12-01'), device(3, '2026-12-03')]);

    await emit('/topic/devices/ordered', device(2, '2026-12-02'));

    expect(shownIds()).toEqual(['#1', '#2', '#3']);
  });

  it('removes a device that is not ordered anymore', async () => {
    await render([device(1), device(2), device(3)]);

    await emit('/topic/devices/ordered!', 2);

    expect(shownIds()).toEqual(['#1', '#3']);
  });

  it('ignores the removal of an unknown device', async () => {
    await render([device(1)]);

    await emit('/topic/devices/ordered!', 99);

    expect(shownIds()).toEqual(['#1']);
  });

  it('shows only the first ten rows until expanded', async () => {
    await render(Array.from({ length: 12 }, (_, index) => device(index + 1)));
    const toggle: HTMLButtonElement = fixture.nativeElement.querySelector('.toggle-rows');

    expect(shownIds()).toHaveLength(10);
    expect(toggle.textContent).toContain('Show 2 more');

    toggle.click();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(shownIds()).toHaveLength(12);
    expect(toggle.textContent).toContain('Show less');
    expect(toggle.getAttribute('aria-expanded')).toBe('true');
  });

  it('shows no toggle for ten rows or fewer', async () => {
    await render(Array.from({ length: 10 }, (_, index) => device(index + 1)));

    expect(fixture.nativeElement.querySelector('.toggle-rows')).toBeNull();
  });
});
