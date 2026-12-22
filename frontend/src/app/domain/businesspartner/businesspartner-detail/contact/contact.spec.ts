import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, Router } from '@angular/router';
import {
  BusinessPartnerAddressExtractionControllerService,
  BusinessPartnerControllerService,
} from '@api/businesspartner';
import { of } from 'rxjs';
import { NAV_ITEM, textOf } from '../../../../../testing/card';
import { writableResource } from '../../../../../testing/writable-resource';
import { Contact } from './contact';

const PERSON = {
  type: 'PERSON',
  id: 4,
  firstName: 'Erika',
  lastName: 'Musterfrau',
  email: 'erika@example.org',
  scammer: false,
  address: {
    street: 'Hauptstrasse',
    houseNumber: '1',
    zipCode: '1010',
    city: 'Wien',
    country: 'Austria',
  },
};

describe('Contact', () => {
  const extractAddressFromImage = vi.fn();
  const navigate = vi.fn();
  const resource = writableResource<Record<string, unknown>>(undefined);

  function create(query: Record<string, string> = {}, partner: Record<string, unknown> = PERSON) {
    resource.value.set(partner);
    resource.reload.mockReset();
    navigate.mockReset();
    extractAddressFromImage.mockReset().mockReturnValue(of(undefined));
    TestBed.configureTestingModule({
      providers: [
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { queryParamMap: convertToParamMap(query) } },
        },
        { provide: Router, useValue: { navigate } },
        {
          provide: BusinessPartnerControllerService,
          useValue: { getBusinessPartnerDetailsResource: vi.fn(() => resource) },
        },
        {
          provide: BusinessPartnerAddressExtractionControllerService,
          useValue: { extractAddressFromImage },
        },
      ],
    });
    const fixture = TestBed.createComponent(Contact);
    fixture.componentRef.setInput('businessPartnerId', 4);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    return fixture;
  }

  it('shows name, address and contact data of a person', () => {
    const fixture = create();

    expect(textOf(fixture)).toContain('Erika Musterfrau');
    expect(textOf(fixture)).toContain('Hauptstrasse 1');
    expect(textOf(fixture)).toContain('1010 Wien');
    expect(textOf(fixture)).toContain('E-Mail: erika@example.org');
    expect(textOf(fixture)).toContain('Telephone: -');
  });

  it('shows the uid and the contact person of a company', () => {
    const fixture = create({}, { ...PERSON, type: 'COMPANY', uid: 'ATU12345678' });

    expect(textOf(fixture)).toContain('UID: ATU12345678');
    expect(textOf(fixture)).toContain('Contact Person');
  });

  it('flags a scammer', () => {
    const fixture = create({}, { ...PERSON, scammer: true });

    expect(textOf(fixture)).toContain('Scammer');
  });

  it('opens the address editing from the query parameter', () => {
    expect(create().componentInstance.addressEditModeActive()).toBe(false);
    TestBed.resetTestingModule();

    expect(create({ editAddress: 'true' }).componentInstance.addressEditModeActive()).toBe(true);
  });

  it('updates the flag of the scammer locally', () => {
    const component = create().componentInstance;

    component.setScammerFlag(true);

    expect(component.businessPartner()).toEqual({ ...PERSON, scammer: true });
  });

  it('extracts the address from the chosen image and reloads the partner', () => {
    const component = create().componentInstance;
    const image = new File(['x'], 'label.png', { type: 'image/png' });
    component.form.controls.shippingLabelImage.setValue([image] as unknown as FileList);

    component.updateAddress();

    expect(extractAddressFromImage).toHaveBeenCalledWith(4, image);
    expect(resource.reload).toHaveBeenCalled();
    expect(component.success()).toBe(true);
    expect(component.isLoading()).toBe(false);
    expect(component.form.controls.shippingLabelImage.value).toBeNull();
  });

  it('only resets the form when no image is chosen', () => {
    const component = create().componentInstance;
    component.form.controls.shippingLabelImage.setValue([] as unknown as FileList);

    component.updateAddress();

    expect(extractAddressFromImage).not.toHaveBeenCalled();
    expect(component.isLoading()).toBe(false);
  });

  it('closes the editing when cancelled without a device', () => {
    const component = create({ editAddress: 'true' }).componentInstance;

    component.cancelForm();

    expect(component.addressEditModeActive()).toBe(false);
    expect(navigate).not.toHaveBeenCalled();
  });

  it('returns to the device when cancelled', () => {
    const component = create({ editAddress: 'true', deviceId: '7' }).componentInstance;

    component.cancelForm();

    expect(navigate).toHaveBeenCalledWith(['/devices', 7]);
    expect(component.addressEditModeActive()).toBe(true);
  });
});
