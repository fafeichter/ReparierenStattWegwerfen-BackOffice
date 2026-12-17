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
  CreateBusinessPartnerCompanyBuyerRequest,
  DeviceBusinessPartnerCompanyControllerService,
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
    ClrBadge,
    ClrCardModule,
  ],
  selector: 'app-company',
  styleUrl: './company.css',
  templateUrl: './company.html',
})
export class Company {
  businessPartnerCompanyForm = new FormGroup({
    company: new FormGroup({
      name: new FormControl<string | null>(null, [Validators.required]),
      uid: new FormControl<string | null>(null, [
        Validators.required,
        Validators.minLength(8),
        Validators.maxLength(32),
      ]),
    }),
    contactPerson: new FormGroup({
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
  protected readonly encodeURIComponent = encodeURIComponent;
  private readonly countriesResource = inject(
    BusinessPartnerAddressCountryControllerService,
  ).getAllCountriesResource();
  readonly businessPartnerAddressCountries = computed(() =>
    this.countriesResource.hasValue() ? this.countriesResource.value() : [],
  );
  private deviceBusinessPartnerCompanyApi = inject(DeviceBusinessPartnerCompanyControllerService);
  private router = inject(Router);

  constructor() {
    const uidControl = this.businessPartnerCompanyForm.controls.company.controls.uid;

    uidControl.valueChanges.subscribe((uid) => {
      const uidUpperCase = uid?.toUpperCase() ?? null;

      if (uid !== uidUpperCase) {
        uidControl.setValue(uidUpperCase, { emitEvent: false });
      }
    });
  }

  countryLabel(country: BusinessPartnerAddressCountryResponse): string {
    return `${country.code} - ${country.name}`;
  }

  createBusinessPartnerCompany() {
    this.isSubmitting.set(true);

    const companyValues = this.businessPartnerCompanyForm.value.company;
    const contactPersonValues = this.businessPartnerCompanyForm.value.contactPerson;
    const addressValues = this.businessPartnerCompanyForm.value.address;

    const countryValue = addressValues!.country;
    const country = this.businessPartnerAddressCountries().find(
      (country) => this.countryLabel(country) === countryValue,
    );

    const businessPartnerCompany: CreateBusinessPartnerCompanyBuyerRequest = {
      company: {
        name: companyValues!.name!.trim(),
        uid: companyValues!.uid!.trim(),
      },
      contactPerson: {
        firstName: contactPersonValues!.firstName!.trim(),
        lastName: contactPersonValues!.lastName!.trim(),
      },
      address: {
        street: addressValues!.street!.trim(),
        houseNumber: addressValues!.houseNumber!.trim(),
        zipCode: addressValues!.zipCode!.trim(),
        city: addressValues!.city!.trim(),
        countryId: country!.id as number,
      },
    };

    this.deviceBusinessPartnerCompanyApi
      .createBuyerBusinessPartnerCompanyForDevice(this.deviceId()!, businessPartnerCompany)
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
