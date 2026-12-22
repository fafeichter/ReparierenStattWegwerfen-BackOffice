import { TestBed } from '@angular/core/testing';
import { DeviceSellingAccessoriesControllerService } from '@api/device';
import { of } from 'rxjs';
import { writableResource } from '../../../../../../../testing/writable-resource';
import { SellingAccessoriesModal } from './selling-accessories-modal';

describe('SellingAccessoriesModal', () => {
  const updateSellingAccessories = vi.fn();
  const getSellingAccessoriesResource = vi.fn();
  const resource = writableResource<Record<string, unknown>>(undefined);

  function create(accessories: Record<string, unknown> | undefined) {
    resource.value.set(accessories);
    updateSellingAccessories.mockReset().mockReturnValue(of(undefined));
    getSellingAccessoriesResource.mockReset().mockReturnValue(resource);
    TestBed.configureTestingModule({
      providers: [
        {
          provide: DeviceSellingAccessoriesControllerService,
          useValue: { getSellingAccessoriesResource, updateSellingAccessories },
        },
      ],
    });
    const fixture = TestBed.createComponent(SellingAccessoriesModal);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.componentRef.setInput('modalOpen', false);
    fixture.detectChanges();

    return fixture;
  }

  it('loads the accessories only while the modal is open', () => {
    const fixture = create(undefined);
    const params = getSellingAccessoriesResource.mock.calls[0][0] as () => unknown;
    expect(params()).toBeUndefined();

    fixture.componentRef.setInput('modalOpen', true);

    expect(params()).toEqual({ deviceId: 7 });
  });

  it('fills the form and treats missing values as not included', () => {
    const fixture = create({ charger: true, chargingCable: null });

    fixture.detectChanges();

    expect(fixture.componentInstance['accessoriesForm'].value).toEqual({
      charger: true,
      chargingCable: false,
      originalPackaging: false,
    });
  });

  it('requires an answer for every accessory', () => {
    const component = create(undefined).componentInstance;

    expect(component.accessoriesForm.valid).toBe(false);
  });

  it('saves the accessories, closes the modal and reports the save', () => {
    const fixture = create(undefined);
    const component = fixture.componentInstance;
    let saved = 0;
    component.saved.subscribe(() => saved++);
    fixture.componentRef.setInput('modalOpen', true);
    component.accessoriesForm.setValue({
      charger: true,
      chargingCable: false,
      originalPackaging: true,
    });

    component['updateAccessories']();

    const expected = { charger: true, chargingCable: false, originalPackaging: true };
    expect(updateSellingAccessories).toHaveBeenCalledWith(7, expected);
    expect(component.modalOpen()).toBe(false);
    expect(component.isSubmitting()).toBe(false);
    expect(resource.value()).toEqual(expected);
    expect(saved).toBe(1);
  });
});
