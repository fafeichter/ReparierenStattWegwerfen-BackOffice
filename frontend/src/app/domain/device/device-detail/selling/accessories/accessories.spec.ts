import { TestBed } from '@angular/core/testing';
import { DeviceSellingAccessoriesControllerService } from '@api/device';
import { fakeResource } from '../../../../../../testing/fake-resource';
import { FakeStompService } from '../../../../../../testing/fake-stomp-service';
import { textOf } from '../../../../../../testing/card';
import { StompService } from '../../../../../websocket/stomp-service';
import { Accessories } from './accessories';

describe('Accessories', () => {
  let stomp: FakeStompService;

  function create(accessories: unknown) {
    stomp = new FakeStompService();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        {
          provide: DeviceSellingAccessoriesControllerService,
          useValue: {
            getSellingAccessoriesResource: vi.fn(() => fakeResource(accessories)),
            updateSellingAccessories: vi.fn(),
          },
        },
      ],
    });
    const fixture = TestBed.createComponent(Accessories);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.detectChanges();

    return fixture;
  }

  it('shows which accessories are included', () => {
    const fixture = create({ charger: true, chargingCable: false, originalPackaging: null });

    expect(textOf(fixture)).toContain('Charger Yes');
    expect(textOf(fixture)).toContain('Charging Cable No');
    expect(textOf(fixture)).toContain('Original Packaging -');
  });

  it('shows the accessories pushed over the websocket', () => {
    const fixture = create({ charger: true, chargingCable: false, originalPackaging: null });

    stomp.emit('/topic/devices/7/selling/accessories', {
      charger: false,
      chargingCable: true,
      originalPackaging: true,
    });
    fixture.detectChanges();

    expect(textOf(fixture)).toContain('Charger No');
    expect(textOf(fixture)).toContain('Charging Cable Yes');
    expect(textOf(fixture)).toContain('Original Packaging Yes');
  });

  it('starts with a closed modal', () => {
    expect(create(undefined).componentInstance.modalOpen()).toBe(false);
  });
});
