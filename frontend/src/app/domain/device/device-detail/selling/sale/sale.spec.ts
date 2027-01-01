import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import {
  DeviceBusinessPartnerControllerService,
  DeviceSellingControllerService,
} from '@api/device';
import { of } from 'rxjs';
import { FakeStompService } from '../../../../../../testing/fake-stomp-service';
import { writableResource } from '../../../../../../testing/writable-resource';
import { StompService } from '../../../../../websocket/stomp-service';
import { textOf } from '../../../../../../testing/card';
import { Sale } from './sale';

describe('Sale', () => {
  const setBuyerToAsGoodAsNew = vi.fn();
  const unsetBuyer = vi.fn();
  const resource = writableResource<Record<string, unknown>>(undefined);
  let stomp: FakeStompService;

  function create(selling: Record<string, unknown> | undefined) {
    resource.value.set(selling);
    resource.update.mockReset();
    setBuyerToAsGoodAsNew.mockReset().mockReturnValue(of({ id: 5, name: 'asgoodasnew' }));
    unsetBuyer.mockReset().mockReturnValue(of(undefined));
    stomp = new FakeStompService();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: StompService, useValue: stomp },
        {
          provide: DeviceSellingControllerService,
          useValue: { getDeviceSellingDetailsResource: vi.fn(() => resource) },
        },
        {
          provide: DeviceBusinessPartnerControllerService,
          useValue: { setBuyerToAsGoodAsNew, unsetBuyer },
        },
      ],
    });
    const fixture = TestBed.createComponent(Sale);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.detectChanges();

    return fixture;
  }

  function click(fixture: ReturnType<typeof create>, label: string) {
    const buttons = Array.from(fixture.nativeElement.querySelectorAll('button')) as HTMLElement[];
    buttons.find((button) => button.textContent!.includes(label))!.click();
    fixture.detectChanges();
  }

  it('shows the price and the buyer of the sale', () => {
    const fixture = create({ date: '2026-12-01', price: 250, buyer: { id: 9, name: 'Erika' } });

    expect(textOf(fixture)).toContain('01.12.2026');
    expect(textOf(fixture)).toContain('€250.00');
    expect(textOf(fixture)).toContain('Erika');
  });

  it('offers to add a buyer when there is none', () => {
    const fixture = create({ price: 250 });

    expect(textOf(fixture)).toContain('Sell to asgoodasnew');
  });

  it('sets asgoodasnew as the buyer and leaves the sale to the websocket', () => {
    const fixture = create({ price: 250 });

    click(fixture, 'Sell to asgoodasnew');

    expect(setBuyerToAsGoodAsNew).toHaveBeenCalledWith(7);
    expect(fixture.componentInstance.deviceSelling()).toEqual({ price: 250 });
  });

  it('unsets the buyer and leaves the sale to the websocket', () => {
    const fixture = create({ price: 250, buyer: { id: 9, name: 'Erika' } });

    click(fixture, 'Unset');

    expect(unsetBuyer).toHaveBeenCalledWith(7);
    expect(fixture.componentInstance.deviceSelling()).toEqual({
      price: 250,
      buyer: { id: 9, name: 'Erika' },
    });
  });

  it('shows and removes the buyer pushed over the websocket', () => {
    const fixture = create({ price: 250 });

    stomp.emit('/topic/devices/7/selling/buyer', { id: 9, name: 'Erika' });
    fixture.detectChanges();
    expect(textOf(fixture)).toContain('Erika');
    expect(textOf(fixture)).toContain('€250.00');

    stomp.emit('/topic/devices/7/selling/buyer', null);
    fixture.detectChanges();
    expect(textOf(fixture)).not.toContain('Erika');
    expect(textOf(fixture)).toContain('Sell to asgoodasnew');
  });

  it('takes over the sale pushed through the websocket', () => {
    create({ price: 250 });
    const selling = { price: 300 };

    stomp.emit('/topic/devices/7/selling', selling);

    const updater = resource.update.mock.calls[0][0] as () => unknown;
    expect(updater()).toBe(selling);
  });
});
