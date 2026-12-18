import { Component, computed, inject, input, signal } from '@angular/core';
import { Autofocus } from '../../../../clarity-addons/input/autofocus';
import {
  ClrBadge,
  ClrButtonGroupModule,
  ClrCardModule,
  ClrCommonFormsModule,
  ClrDatalistModule,
  ClrIcon,
  ClrInputModule,
  ClrLoadingModule,
} from '@clr/angular';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import {
  BusinessPartnerAddressCountryControllerService,
  BusinessPartnerAddressCountryResponse,
} from '@api/businesspartner';
import {
  CreateBusinessPartnerPersonBuyerRequest,
  DeviceBusinessPartnerPersonControllerService,
} from '@api/device';

@Component({
  imports: [
    Autofocus,
    ClrButtonGroupModule,
    ClrCommonFormsModule,
    ClrDatalistModule,
    ClrIcon,
    ClrInputModule,
    ReactiveFormsModule,
    ClrLoadingModule,
    ClrCardModule,
    ClrBadge,
  ],
  selector: 'app-person',
  styleUrl: './person.css',
  templateUrl: './person.html',
})
export class Person {
  businessPartnerPersonForm = new FormGroup({
    person: new FormGroup({
      firstName: new FormControl<string | null>(null, [Validators.required]),
      lastName: new FormControl<string | null>(null, [Validators.required]),
    }),
    address: new FormGroup({
      street: new FormControl<string | null>(null, [Validators.required]),
      houseNumber: new FormControl<string | null>(null, [Validators.required]),
      zipCode: new FormControl<string | null>(null, [Validators.required]),
      city: new FormControl<string | null>(null, [Validators.required]),
      country: new FormControl<string | null>(null, [Validators.required]),
    }),
  });
  isSubmitting = signal<boolean>(false);
  deviceId = input.required<number | undefined>();
  private readonly countriesResource = inject(
    BusinessPartnerAddressCountryControllerService,
  ).getAllCountriesResource();
  readonly businessPartnerAddressCountries = computed(() =>
    this.countriesResource.hasValue() ? this.countriesResource.value() : [],
  );
  private deviceBusinessPartnerPersonApi = inject(DeviceBusinessPartnerPersonControllerService);
  private router = inject(Router);

  countryLabel(country: BusinessPartnerAddressCountryResponse): string {
    return `${country.code} - ${country.name}`;
  }

  createBusinessPartnerPerson() {
    this.isSubmitting.set(true);

    const personValues = this.businessPartnerPersonForm.value.person;
    const addressValues = this.businessPartnerPersonForm.value.address;
    const countryValue = addressValues!.country;
    const country = this.businessPartnerAddressCountries().find(
      (country) => this.countryLabel(country) === countryValue,
    );

    const businessPartnerPerson: CreateBusinessPartnerPersonBuyerRequest = {
      person: {
        firstName: personValues!.firstName!.trim(),
        lastName: personValues!.lastName!.trim(),
      },
      address: {
        street: addressValues!.street!.trim(),
        houseNumber: addressValues!.houseNumber!.trim(),
        zipCode: addressValues!.zipCode!.trim(),
        city: addressValues!.city!.trim(),
        countryId: country!.id as number,
      },
    };

    this.deviceBusinessPartnerPersonApi
      .createBuyerBusinessPartnerPersonForDevice(this.deviceId()!, businessPartnerPerson)
      .subscribe(() => {
        this.isSubmitting.set(false);

        if (!this.deviceId()) {
          this.isSubmitting.set(false);
        } else {
          this.router.navigate(['/devices', this.deviceId()]);
        }
      });
  }

  cancelForm() {
    if (!this.deviceId()) {
      this.isSubmitting.set(false);
    } else {
      this.router.navigate(['/devices', this.deviceId()]);
    }
  }
}
