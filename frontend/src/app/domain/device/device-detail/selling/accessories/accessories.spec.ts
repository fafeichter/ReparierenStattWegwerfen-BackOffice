import { TestBed } from '@angular/core/testing';
import { DeviceSellingAccessoriesControllerService } from '@api/device';
import { fakeResource } from '../../../../../../testing/fake-resource';
import { textOf } from '../../../../../../testing/card';
import { Accessories } from './accessories';

describe('Accessories', () => {
  function create(accessories: unknown) {
    TestBed.configureTestingModule({
      providers: [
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

  it('starts with a closed modal', () => {
    expect(create(undefined).componentInstance.modalOpen()).toBe(false);
  });
});
