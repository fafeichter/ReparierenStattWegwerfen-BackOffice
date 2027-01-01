import { registerLocaleData } from '@angular/common';
import localeAt from '@angular/common/locales/de-AT';
import { LOCALE_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { DeviceSellingControllerService } from '@api/device';
import { of } from 'rxjs';
import { StatusChangedModal } from './status-changed-modal';

registerLocaleData(localeAt);

describe('StatusChangedModal', () => {
  const setSellingDetails = vi.fn();

  function create() {
    setSellingDetails.mockReset().mockReturnValue(of(undefined));
    TestBed.configureTestingModule({
      providers: [
        { provide: LOCALE_ID, useValue: 'de-AT' },
        { provide: DeviceSellingControllerService, useValue: { setSellingDetails } },
      ],
    });
    const fixture = TestBed.createComponent(StatusChangedModal);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.componentRef.setInput('modalOpen', true);
    fixture.detectChanges();

    return fixture.componentInstance;
  }

  it('proposes today as the selling date', () => {
    const component = create();
    const today = new Date();
    const day = String(today.getDate()).padStart(2, '0');
    const month = String(today.getMonth() + 1).padStart(2, '0');

    expect(component.form.controls.sellingDate.value).toBe(
      `${day}.${month}.${today.getFullYear()}`,
    );
  });

  it('needs a price of at least one cent', () => {
    const component = create();

    component.form.controls.sellingPrice.setValue(0);
    expect(component.form.valid).toBe(false);

    component.form.controls.sellingPrice.setValue(0.01);
    expect(component.form.valid).toBe(true);
  });

  it('sends the date as iso string and closes the modal', () => {
    const component = create();
    component.form.setValue({ sellingPrice: 350, sellingDate: '5.3.2026' });

    component.setSellingDetails();

    expect(setSellingDetails).toHaveBeenCalledWith(7, {
      sellingPrice: 350,
      sellingDate: '2026-03-05',
    });
    expect(component.modalOpen()).toBe(false);
    expect(component.isSubmitting()).toBe(false);
  });

  it('sends the date picked in the native date field on smartphones', () => {
    const component = create();
    component.form.setValue({ sellingPrice: 350, sellingDate: '2026-12-15' });

    component.setSellingDetails();

    expect(setSellingDetails).toHaveBeenCalledWith(7, {
      sellingPrice: 350,
      sellingDate: '2026-12-15',
    });
    expect(component.modalOpen()).toBe(false);
  });

  it('does not accept a date in the future', () => {
    const component = create();

    component.form.setValue({ sellingPrice: 350, sellingDate: '2999-12-31' });
    expect(component.form.valid).toBe(false);

    component.form.setValue({ sellingPrice: 350, sellingDate: '31.12.2999' });
    expect(component.form.valid).toBe(false);
  });

  it('also accepts a date separated by slashes', () => {
    const component = create();
    component.form.setValue({ sellingPrice: 10, sellingDate: '24/12/2026' });

    component.setSellingDetails();

    expect(setSellingDetails).toHaveBeenCalledWith(7, {
      sellingPrice: 10,
      sellingDate: '2026-12-24',
    });
  });
});
