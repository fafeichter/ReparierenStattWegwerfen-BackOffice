import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { DeviceEarningsControllerService } from '@api/device';
import { FakeStompService } from '../../../../../testing/fake-stomp-service';
import { StompService } from '../../../../websocket/stomp-service';
import { Earnings } from './earnings';

describe('Earnings', () => {
  let stomp: FakeStompService;
  const value = signal<number | undefined>(undefined);
  const update = vi.fn();

  function create() {
    stomp = new FakeStompService();
    update.mockReset();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        {
          provide: DeviceEarningsControllerService,
          useValue: {
            getDeviceEarningsResource: vi.fn(() => ({
              hasValue: () => value() !== undefined,
              value,
              update,
            })),
          },
        },
      ],
    });

    const fixture = TestBed.createComponent(Earnings);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.detectChanges();

    return fixture;
  }

  function text(fixture: ReturnType<typeof create>): string {
    return fixture.nativeElement.textContent.replace(/\s+/g, ' ');
  }

  it('shows a gain in euro', () => {
    value.set(125.5);

    const fixture = create();

    expect(text(fixture)).toContain('Gewinn');
    expect(text(fixture)).toContain('€125.50');
    expect(fixture.nativeElement.querySelector('.text-green-800')).not.toBeNull();
  });

  it('shows a loss in red', () => {
    value.set(-20);

    const fixture = create();

    expect(text(fixture)).toContain('Verlust');
    expect(fixture.nativeElement.querySelector('.text-red-800')).not.toBeNull();
  });

  it('starts with zero before the earnings are loaded', () => {
    value.set(undefined);

    expect(text(create())).toContain('€0.00');
  });

  it('takes over the earnings pushed through the websocket', () => {
    value.set(10);
    create();

    stomp.emit('/topic/devices/7/earnings', 99);

    const updater = update.mock.calls[0][0] as () => number;
    expect(updater()).toBe(99);
  });
});
