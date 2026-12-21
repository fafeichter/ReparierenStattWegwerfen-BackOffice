import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { BusinessPartnerAddressCountryControllerService } from '@api/businesspartner';
import { DeviceBusinessPartnerPersonControllerService } from '@api/device';
import { of } from 'rxjs';
import { fakeResource } from '../../../../../testing/fake-resource';
import { Person } from './person';

const AUSTRIA = { id: 1, code: 'AT', name: 'Austria' };
const GERMANY = { id: 2, code: 'DE', name: 'Germany' };

describe('Person', () => {
  const createBuyer = vi.fn();
  let fixture: ComponentFixture<Person>;
  let component: Person;
  let navigate: ReturnType<typeof vi.spyOn>;

  function fillValidForm(): void {
    component.businessPartnerPersonForm.setValue({
      person: { firstName: '  Max ', lastName: ' Mustermann  ' },
      address: {
        street: ' Hauptstrasse ',
        houseNumber: ' 1a ',
        zipCode: ' 1010 ',
        city: ' Wien ',
        country: 'DE - Germany',
      },
    });
  }

  beforeEach(async () => {
    createBuyer.mockReset().mockReturnValue(of(undefined));
    await TestBed.configureTestingModule({
      imports: [Person],
      providers: [
        provideRouter([]),
        {
          provide: BusinessPartnerAddressCountryControllerService,
          useValue: { getAllCountriesResource: () => fakeResource([AUSTRIA, GERMANY]) },
        },
        {
          provide: DeviceBusinessPartnerPersonControllerService,
          useValue: { createBuyerBusinessPartnerPersonForDevice: createBuyer },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Person);
    component = fixture.componentInstance;
    navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    fixture.componentRef.setInput('deviceId', 5);
    fixture.detectChanges();
  });

  it('is invalid until every field is filled', () => {
    expect(component.businessPartnerPersonForm.valid).toBe(false);

    fillValidForm();
    expect(component.businessPartnerPersonForm.valid).toBe(true);

    component.businessPartnerPersonForm.controls.address.controls.city.setValue('');
    expect(component.businessPartnerPersonForm.valid).toBe(false);
  });

  it('labels a country with its code and name', () => {
    expect(component.countryLabel(AUSTRIA as never)).toBe('AT - Austria');
  });

  it('offers the loaded countries', () => {
    expect(component.businessPartnerAddressCountries()).toEqual([AUSTRIA, GERMANY]);
  });

  it('creates the buyer for the device with trimmed values and the id of the selected country', () => {
    fillValidForm();

    component.createBusinessPartnerPerson();

    expect(createBuyer).toHaveBeenCalledWith(5, {
      person: { firstName: 'Max', lastName: 'Mustermann' },
      address: {
        street: 'Hauptstrasse',
        houseNumber: '1a',
        zipCode: '1010',
        city: 'Wien',
        countryId: 2,
      },
    });
  });

  it('goes back to the device after the buyer was created', () => {
    fillValidForm();

    component.createBusinessPartnerPerson();

    expect(component.isSubmitting()).toBe(false);
    expect(navigate).toHaveBeenCalledWith(['/devices', 5]);
  });

  it('shows the submitting state until the request is answered', () => {
    fillValidForm();
    createBuyer.mockReturnValue(
      new (class {
        subscribe(): void {
          // never answers
        }
      })(),
    );

    component.createBusinessPartnerPerson();

    expect(component.isSubmitting()).toBe(true);
    expect(navigate).not.toHaveBeenCalled();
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
