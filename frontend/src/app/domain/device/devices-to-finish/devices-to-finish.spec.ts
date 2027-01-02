import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { DeviceSearchControllerService, DeviceToFinishResponse } from '@api/device';
import { fakeResource } from '../../../../testing/fake-resource';
import { FakeStompService } from '../../../../testing/fake-stomp-service';
import { StompService } from '../../../websocket/stomp-service';
import { DevicesToFinish } from './devices-to-finish';

function device(
  deviceId: number,
  sortOrder: number,
  statusDate = '2026-12-01',
): DeviceToFinishResponse {
  return {
    deviceId,
    statusDate: `${statusDate}T10:00:00`,
    status: { id: sortOrder, name: `Status ${sortOrder}`, sortOrder },
    model: { id: 1, name: 'MacBook Pro' },
  } as DeviceToFinishResponse;
}

describe('DevicesToFinish', () => {
  let fixture: ComponentFixture<DevicesToFinish>;
  let stomp: FakeStompService;

  async function render(devices: DeviceToFinishResponse[]): Promise<void> {
    stomp = new FakeStompService();
    await TestBed.configureTestingModule({
      imports: [DevicesToFinish],
      providers: [
        provideRouter([]),
        { provide: StompService, useValue: stomp },
        {
          provide: DeviceSearchControllerService,
          useValue: {
            getDevicesToFinishResource: () => fakeResource({ totalCost: 779.89, devices }),
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(DevicesToFinish);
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
    await render([device(1, 10), device(2, 20)]);

    expect(shownIds()).toEqual(['#1', '#2']);
  });

  it('shows number, devices per status and total cost in the header', async () => {
    await render([device(1, 10), device(2, 10), device(3, 20)]);

    expect(header()).toBe('3 Zum Fertigstellen 2 Status 10 · 1 Status 20 €779.89 Total cost');

    await emit('/topic/devices/to-finish', device(1, 30));
    await emit('/topic/devices/to-finish/total-cost', 350);

    expect(header()).toBe(
      '3 Zum Fertigstellen 1 Status 10 · 1 Status 20 · 1 Status 30 €350.00 Total cost',
    );
  });

  it('adds a pushed device ordered by the status', async () => {
    await render([device(1, 10), device(3, 30)]);

    await emit('/topic/devices/to-finish', device(2, 20));

    expect(shownIds()).toEqual(['#1', '#2', '#3']);
  });

  it('replaces the entry of a device that is pushed again', async () => {
    await render([device(1, 10), device(2, 20)]);

    await emit('/topic/devices/to-finish', device(1, 30));

    expect(shownIds()).toEqual(['#2', '#1']);
  });

  it('removes a device that does not need to be finished anymore', async () => {
    await render([device(1, 10), device(2, 20)]);

    await emit('/topic/devices/to-finish!', 1);

    expect(shownIds()).toEqual(['#2']);
  });

  it('shows only the first ten rows until expanded', async () => {
    await render(Array.from({ length: 11 }, (_, index) => device(index + 1, index + 1)));
    const toggle: HTMLButtonElement = fixture.nativeElement.querySelector('.toggle-rows');

    expect(shownIds()).toHaveLength(10);
    expect(toggle.textContent).toContain('Show 1 more');

    toggle.click();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(shownIds()).toHaveLength(11);
  });
});
