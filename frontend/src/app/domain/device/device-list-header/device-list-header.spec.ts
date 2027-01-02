import { registerLocaleData } from '@angular/common';
import localeAt from '@angular/common/locales/de-AT';
import { LOCALE_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { textOf } from '../../../../testing/card';
import { DeviceListHeader } from './device-list-header';

registerLocaleData(localeAt);

describe('DeviceListHeader', () => {
  it('shows the number of devices, label, subtitle and total cost', () => {
    TestBed.configureTestingModule({ providers: [{ provide: LOCALE_ID, useValue: 'de-AT' }] });
    const fixture = TestBed.createComponent(DeviceListHeader);
    fixture.componentRef.setInput('count', 4);
    fixture.componentRef.setInput('label', 'Zum Fertigstellen');
    fixture.componentRef.setInput('subtitle', '4 eingetroffen');
    fixture.componentRef.setInput('totalCost', 2919.56);
    fixture.detectChanges();

    expect(textOf(fixture)).toBe('4 Zum Fertigstellen 4 eingetroffen € 2.919,56 Total cost');
  });
});
