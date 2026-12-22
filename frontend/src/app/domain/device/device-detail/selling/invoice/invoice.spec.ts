import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { DeviceSellingInvoiceControllerService } from '@api/device';
import { FakeStompService } from '../../../../../../testing/fake-stomp-service';
import { StompService } from '../../../../../websocket/stomp-service';
import { Invoice } from './invoice';

describe('Invoice', () => {
  const value = signal<number | undefined>(undefined);
  const update = vi.fn();
  let stomp: FakeStompService;

  function create() {
    stomp = new FakeStompService();
    update.mockReset();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        {
          provide: DeviceSellingInvoiceControllerService,
          useValue: {
            getDeviceSellingInvoiceNumberResource: vi.fn(() => ({
              hasValue: () => value() !== undefined,
              value,
              update,
            })),
          },
        },
      ],
    });
    const fixture = TestBed.createComponent(Invoice);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.detectChanges();

    return fixture;
  }

  it('has no invoice number before it is loaded', () => {
    value.set(undefined);

    expect(create().componentInstance.invoiceNumber()).toBeUndefined();
  });

  it('shows the loaded invoice number', () => {
    value.set(2026001);

    const fixture = create();

    expect(fixture.componentInstance.invoiceNumber()).toBe(2026001);
    expect(fixture.nativeElement.textContent).toContain('2026001');
  });

  it('takes over the invoice number pushed through the websocket', () => {
    value.set(1);
    create();

    stomp.emit('/topic/devices/7/selling/invoice/number', 2026002);

    const updater = update.mock.calls[0][0] as () => number;
    expect(updater()).toBe(2026002);
  });
});
