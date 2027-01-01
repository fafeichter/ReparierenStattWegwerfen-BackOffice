import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { DeviceCreationControllerService, DeviceSearchControllerService } from '@api/device';
import { ModelResolutionControllerService } from '@api/model';
import { of } from 'rxjs';
import { AddDevice } from './add-device';

const AD_URL = 'https://www.willhaben.at/iad/macbook-123';

const FOUND = {
  model: { id: 3, name: 'MacBook Pro 14' },
  modelColor: { id: 4 },
  modelAppleSilicon: { id: 5 },
  modelAppleSiliconUnifiedMemory: { id: 6 },
  modelStorage: { id: 7 },
  serialNumber: 'C02ABCDE1234',
  batteryMaximumCapacity: 88,
  batteryCycleCount: 150,
  reportedDefect: 'Cracked screen',
  sellerFirstName: 'Max',
  sellerLastName: 'Mustermann',
};

interface Internals {
  resolveModelDetails(): void;
  getConfidenceColor(confidence: number | undefined): string;
}

describe('AddDevice', () => {
  const findDeviceIds = vi.fn();
  const createNewDevice = vi.fn();
  const resolveModelDetailsFromAd = vi.fn();

  function create() {
    findDeviceIds.mockReset().mockReturnValue(of([]));
    createNewDevice.mockReset().mockReturnValue(of(42));
    resolveModelDetailsFromAd.mockReset().mockReturnValue(of(FOUND));
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: DeviceSearchControllerService, useValue: { findDeviceIds } },
        { provide: DeviceCreationControllerService, useValue: { createNewDevice } },
        { provide: ModelResolutionControllerService, useValue: { resolveModelDetailsFromAd } },
      ],
    });

    const fixture = TestBed.createComponent(AddDevice);
    fixture.detectChanges();
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);

    return { fixture, component: fixture.componentInstance, navigate };
  }

  function internals(component: AddDevice): Internals {
    return component as unknown as Internals;
  }

  it('starts with today as buying date in the Austrian format', () => {
    const { component } = create();
    const now = new Date();

    const expected = `${now.getDate()}.${now.getMonth() + 1}.${now.getFullYear()}`;
    expect(component.form.controls.buyingDate.value).toBe(expected);
  });

  it('requires an ad url with http(s) and a price of at least one cent', () => {
    const { component } = create();
    const { url, price } = component.form.controls;

    expect(component.form.valid).toBe(false);

    url.setValue('not a url');
    price.setValue(10);
    expect(url.valid).toBe(false);

    url.setValue(AD_URL);
    expect(component.form.valid).toBe(true);

    price.setValue(0);
    expect(price.hasError('min')).toBe(true);
  });

  it('colors the model confidence', () => {
    const { component } = create();
    const color = (confidence?: number) => internals(component).getConfidenceColor(confidence);

    expect(color(undefined)).toBe('Tomato');
    expect(color(0)).toBe('Tomato');
    expect(color(4)).toBe('Tomato');
    expect(color(5)).toBe('BlanchedAlmond');
    expect(color(7)).toBe('BlanchedAlmond');
    expect(color(8)).toBe('YellowGreen');
    expect(color(10)).toBe('YellowGreen');
  });

  it('does not create a device while the form is invalid', () => {
    const { component, navigate } = create();

    component.addDevice();

    expect(createNewDevice).not.toHaveBeenCalled();
    expect(component.isSubmitting()).toBe(false);
    expect(component.form.touched).toBe(true);
    expect(navigate).not.toHaveBeenCalled();
  });

  it('resolves the model and looks for devices with the same ad url', () => {
    findDeviceIds.mockReturnValue(of([7, 8]));
    const { component } = create();
    findDeviceIds.mockReturnValue(of([7, 8]));
    component.form.controls.url.setValue(AD_URL);

    internals(component).resolveModelDetails();

    expect(findDeviceIds).toHaveBeenCalledWith(undefined, AD_URL);
    expect(resolveModelDetailsFromAd).toHaveBeenCalledWith(AD_URL);
    expect(component.devicesWithSameAdUrl()).toEqual([7, 8]);
    expect(component.found()).toEqual(FOUND);
    expect(component.isLoadingModel()).toBe(false);
    expect(component.isLoadingDevicesWithSameUrl()).toBe(false);
  });

  it('does not resolve anything for an invalid url', () => {
    const { component } = create();
    component.form.controls.url.setValue('nope');

    internals(component).resolveModelDetails();

    expect(resolveModelDetailsFromAd).not.toHaveBeenCalled();
    expect(findDeviceIds).not.toHaveBeenCalled();
    expect(component.found()).toBeUndefined();
  });

  it('creates the device with the resolved model and opens it', () => {
    const { component, navigate } = create();
    component.form.setValue({ url: `  ${AD_URL} `, price: 450, buyingDate: '05.12.2026' });
    component.found.set(FOUND as never);

    component.addDevice();

    expect(createNewDevice).toHaveBeenCalledWith({
      businessPartnerPlaceholder: { firstName: 'Max', lastName: 'Mustermann' },
      buyingDate: '2026-12-05',
      modelId: 3,
      purchasePrice: 450,
      modelColorId: 4,
      modelAppleSiliconId: 5,
      modelAppleSiliconUnifiedMemoryId: 6,
      modelStorageId: 7,
      url: AD_URL,
      serialNumber: 'C02ABCDE1234',
      batteryMaximumCapacity: 88,
      batteryCycleCount: 150,
      defect: 'Cracked screen',
    });
    expect(component.isSubmitting()).toBe(true);
    expect(navigate).toHaveBeenCalledWith(['/devices', 42]);
  });

  it('pads day and month of the buying date and accepts slashes', () => {
    const { component } = create();
    component.form.setValue({ url: AD_URL, price: 1, buyingDate: '5/3/2026' });
    component.found.set(FOUND as never);

    component.addDevice();

    expect(createNewDevice.mock.calls[0][0].buyingDate).toBe('2026-03-05');
  });

  it('accepts the date of a native date field on smartphones', () => {
    const { component } = create();
    component.form.setValue({ url: AD_URL, price: 1, buyingDate: '2026-03-05' });
    component.found.set(FOUND as never);

    component.addDevice();

    expect(createNewDevice.mock.calls[0][0].buyingDate).toBe('2026-03-05');
  });

  it('uses an empty first name when the seller is unknown', () => {
    const { component } = create();
    component.form.setValue({ url: AD_URL, price: 1, buyingDate: '05.12.2026' });
    component.found.set({
      ...FOUND,
      sellerFirstName: undefined,
      sellerLastName: undefined,
    } as never);

    component.addDevice();

    expect(createNewDevice.mock.calls[0][0].businessPartnerPlaceholder).toEqual({
      firstName: '',
      lastName: undefined,
    });
  });

  it('starts with a clean form every time the modal is opened', () => {
    const { fixture, component } = create();
    component.form.controls.url.setValue(AD_URL);
    component.found.set(FOUND as never);
    component.selectedAlternative.set(2);

    component.modalOpen.set(true);
    fixture.detectChanges();

    expect(component.form.controls.url.value).toBe('');
    expect(component.found()).toBeUndefined();
    expect(component.selectedAlternative()).toBe(-1);
  });

  it('forgets the lookup results when the modal is closed', () => {
    const { fixture, component } = create();
    component.modalOpen.set(true);
    fixture.detectChanges();
    component.found.set(FOUND as never);
    component.devicesWithSameAdUrl.set([1]);
    component.isLoadingModel.set(true);

    component.modalOpen.set(false);
    fixture.detectChanges();

    expect(component.found()).toBeUndefined();
    expect(component.devicesWithSameAdUrl()).toBeUndefined();
    expect(component.isLoadingModel()).toBe(false);
  });
});
