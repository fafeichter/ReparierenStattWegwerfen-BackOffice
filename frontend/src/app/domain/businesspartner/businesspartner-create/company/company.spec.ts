import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { BusinessPartnerAddressCountryControllerService } from '@api/businesspartner';
import { DeviceBusinessPartnerCompanyControllerService } from '@api/device';
import { of } from 'rxjs';
import { fakeResource } from '../../../../../testing/fake-resource';
import { Company } from './company';

const AUSTRIA = { id: 1, code: 'AT', name: 'Austria' };

describe('Company', () => {
  const createBuyer = vi.fn();
  let fixture: ComponentFixture<Company>;
  let component: Company;
  let navigate: ReturnType<typeof vi.spyOn>;

  function fillValidForm(uid = 'ATU12345678'): void {
    component.businessPartnerCompanyForm.setValue({
      company: { name: ' Muster GmbH ', uid },
      contactPerson: { firstName: ' Erika ', lastName: ' Musterfrau ' },
      address: {
        street: ' Hauptstrasse ',
        houseNumber: ' 1a ',
        zipCode: ' 1010 ',
        city: ' Wien ',
        country: 'AT - Austria',
      },
    });
  }

  beforeEach(async () => {
    createBuyer.mockReset().mockReturnValue(of(undefined));
    await TestBed.configureTestingModule({
      imports: [Company],
      providers: [
        provideRouter([]),
        {
          provide: BusinessPartnerAddressCountryControllerService,
          useValue: { getAllCountriesResource: () => fakeResource([AUSTRIA]) },
        },
        {
          provide: DeviceBusinessPartnerCompanyControllerService,
          useValue: { createBuyerBusinessPartnerCompanyForDevice: createBuyer },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Company);
    component = fixture.componentInstance;
    navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    fixture.componentRef.setInput('deviceId', 5);
    fixture.detectChanges();
  });

  it('is invalid until every field is filled', () => {
    expect(component.businessPartnerCompanyForm.valid).toBe(false);

    fillValidForm();

    expect(component.businessPartnerCompanyForm.valid).toBe(true);
  });

  it('requires a uid of 8 to 32 characters', () => {
    const uid = component.businessPartnerCompanyForm.controls.company.controls.uid;

    uid.setValue('ATU1234');
    expect(uid.hasError('minlength')).toBe(true);

    uid.setValue('A'.repeat(33));
    expect(uid.hasError('maxlength')).toBe(true);

    uid.setValue('ATU12345');
    expect(uid.valid).toBe(true);
  });

  it('converts the uid to upper case while typing', () => {
    const uid = component.businessPartnerCompanyForm.controls.company.controls.uid;

    uid.setValue('atu12345678');

    expect(uid.value).toBe('ATU12345678');
  });

  it('creates the buyer for the device with trimmed values and the id of the selected country', () => {
    fillValidForm();

    component.createBusinessPartnerCompany();

    expect(createBuyer).toHaveBeenCalledWith(5, {
      company: { name: 'Muster GmbH', uid: 'ATU12345678' },
      contactPerson: { firstName: 'Erika', lastName: 'Musterfrau' },
      address: {
        street: 'Hauptstrasse',
        houseNumber: '1a',
        zipCode: '1010',
        city: 'Wien',
        countryId: 1,
      },
    });
  });

  it('goes back to the device after the buyer was created', () => {
    fillValidForm();

    component.createBusinessPartnerCompany();

    expect(component.isSubmitting()).toBe(false);
    expect(navigate).toHaveBeenCalledWith(['/devices', 5]);
  });

  it('goes back to the device when cancelling', () => {
    component.cancelForm();

    expect(navigate).toHaveBeenCalledWith(['/devices', 5]);
  });

  it('stays on the page when cancelling without a device', () => {
    fixture.componentRef.setInput('deviceId', undefined);
    component.isSubmitting.set(true);

    component.cancelForm();

    expect(component.isSubmitting()).toBe(false);
    expect(navigate).not.toHaveBeenCalled();
  });
});
