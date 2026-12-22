import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { DeviceSearchControllerService } from '@api/device';
import { of } from 'rxjs';
import { DeviceSearch } from './device-search';

describe('DeviceSearch', () => {
  const findDeviceIds = vi.fn();

  function create(foundIds: number[] = []) {
    findDeviceIds.mockReset().mockReturnValue(of(foundIds));
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: DeviceSearchControllerService, useValue: { findDeviceIds } },
      ],
    });

    const fixture = TestBed.createComponent(DeviceSearch);
    fixture.detectChanges();
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);

    return { component: fixture.componentInstance, navigate };
  }

  describe('form', () => {
    it('needs exactly one search field', () => {
      const { component } = create();
      const form = component.deviceSearchForm;

      expect(form.hasError('noneProvided')).toBe(true);

      form.patchValue({ deviceId: '12' });
      expect(form.valid).toBe(true);

      form.patchValue({ deviceSerialNumber: 'C02ABC' });
      expect(form.hasError('tooManyProvided')).toBe(true);
    });

    it('treats blank fields as not provided', () => {
      const { component } = create();

      component.deviceSearchForm.patchValue({ deviceId: '   ' });

      expect(component.deviceSearchForm.hasError('noneProvided')).toBe(true);
    });

    it('accepts only positive device ids', () => {
      const { component } = create();
      const deviceId = component.deviceSearchForm.controls.deviceId;

      for (const invalid of ['0', '-3', '1a', '01']) {
        deviceId.setValue(invalid);
        expect(deviceId.valid, invalid).toBe(false);
      }
      deviceId.setValue('15');
      expect(deviceId.valid).toBe(true);
    });

    it('accepts only alphanumeric serial numbers with at least 3 characters', () => {
      const { component } = create();
      const serial = component.deviceSearchForm.controls.deviceSerialNumber;

      for (const invalid of ['AB', 'AB-12', 'AB 12']) {
        serial.setValue(invalid);
        expect(serial.valid, invalid).toBe(false);
      }
      serial.setValue('C02ABC');
      expect(serial.valid).toBe(true);
    });

    it('accepts only http(s) urls with at least 12 characters', () => {
      const { component } = create();
      const url = component.deviceSearchForm.controls.deviceUrl;

      for (const invalid of ['http://a.b', 'ftp://www.willhaben.at/ad', 'www.willhaben.at/ad']) {
        url.setValue(invalid);
        expect(url.valid, invalid).toBe(false);
      }
      url.setValue('https://www.willhaben.at/ad');
      expect(url.valid).toBe(true);
    });
  });

  describe('search', () => {
    it('opens the device with the entered id', () => {
      const { component, navigate } = create();
      component.deviceSearchForm.patchValue({ deviceId: ' 15 ' });

      component.searchDevice();

      expect(navigate).toHaveBeenCalledWith(['/devices', '15']);
      expect(findDeviceIds).not.toHaveBeenCalled();
    });

    it('opens the only device with the entered serial number', () => {
      const { component, navigate } = create([9]);
      component.deviceSearchForm.patchValue({ deviceSerialNumber: ' C02ABC ' });

      component.searchDevice();

      expect(findDeviceIds).toHaveBeenCalledWith('C02ABC');
      expect(navigate).toHaveBeenCalledWith(['/devices', 9]);
    });

    it('reports ambiguous serial numbers', () => {
      const { component, navigate } = create([9, 10]);
      component.deviceSearchForm.patchValue({ deviceSerialNumber: 'C02ABC' });

      component.searchDevice();

      const serial = component.deviceSearchForm.controls.deviceSerialNumber;
      expect(serial.hasError('multipleDevicesFound')).toBe(true);
      expect(serial.touched).toBe(true);
      expect(component.isSubmitting()).toBe(false);
      expect(navigate).not.toHaveBeenCalled();
    });

    it('reports unknown serial numbers', () => {
      const { component } = create([]);
      component.deviceSearchForm.patchValue({ deviceSerialNumber: 'C02ABC' });

      component.searchDevice();

      expect(
        component.deviceSearchForm.controls.deviceSerialNumber.hasError('deviceNotFound'),
      ).toBe(true);
      expect(component.isSubmitting()).toBe(false);
    });

    it('opens the only device with the entered ad url', () => {
      const { component, navigate } = create([4]);
      component.deviceSearchForm.patchValue({ deviceUrl: ' https://www.willhaben.at/ad ' });

      component.searchDevice();

      expect(findDeviceIds).toHaveBeenCalledWith(undefined, 'https://www.willhaben.at/ad');
      expect(navigate).toHaveBeenCalledWith(['/devices', 4]);
    });

    it('reports ambiguous ad urls', () => {
      const { component } = create([4, 5]);
      component.deviceSearchForm.patchValue({ deviceUrl: 'https://www.willhaben.at/ad' });

      component.searchDevice();

      const url = component.deviceSearchForm.controls.deviceUrl;
      expect(url.hasError('multipleDevicesFound')).toBe(true);
      expect(component.isSubmitting()).toBe(false);
    });

    it('reports unknown ad urls', () => {
      const { component } = create([]);
      component.deviceSearchForm.patchValue({ deviceUrl: 'https://www.willhaben.at/ad' });

      component.searchDevice();

      expect(component.deviceSearchForm.controls.deviceUrl.hasError('deviceNotFound')).toBe(true);
    });
  });
});
