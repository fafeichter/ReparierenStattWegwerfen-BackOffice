import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { ReactiveFormsModule } from '@angular/forms';
import {
  ClrButtonGroupModule,
  ClrDatalistModule,
  ClrInputModule,
  ClrLoadingButtonModule,
  ClrLoadingModule,
  ClrRadioModule,
  ClrSelectModule,
} from '@clr/angular';
import { ActivatedRoute, Router } from '@angular/router';
import { map } from 'rxjs';
import { Person } from './person/person';
import { Company } from './company/company';
import { BUSINESS_PARTNER_ICONS } from '../businesspartner-icons';

export enum BusinessPartnerType {
  Person = 'Person',
  Company = 'Company',
}

export const BUSINESS_PARTNER_TYPE_ICONS: Record<BusinessPartnerType, string> = {
  [BusinessPartnerType.Person]: BUSINESS_PARTNER_ICONS.BUSINESS_PARTNER_PERSON,
  [BusinessPartnerType.Company]: BUSINESS_PARTNER_ICONS.BUSINESS_PARTNER_COMPANY,
};

@Component({
  selector: 'app-business-partner-create',
  imports: [
    ClrInputModule,
    ReactiveFormsModule,
    ClrSelectModule,
    ClrButtonGroupModule,
    ClrLoadingModule,
    ClrLoadingButtonModule,
    ClrDatalistModule,
    ClrRadioModule,
    Person,
    Company,
  ],
  templateUrl: './businesspartner-create.html',
  styleUrl: './businesspartner-create.css',
})
export class BusinessPartnerCreate {
  readonly businessPartnerTypes = Object.values(BusinessPartnerType);
  businessPartnerTypeIcons = BUSINESS_PARTNER_TYPE_ICONS;
  protected readonly BusinessPartnerType = BusinessPartnerType;
  private route = inject(ActivatedRoute);
  selectedBusinessPartnerType = toSignal(
    this.route.queryParamMap.pipe(
      map(
        (params) => this.parseBusinessPartnerType(params.get('type')) ?? BusinessPartnerType.Person,
      ),
    ),
    { requireSync: true },
  );
  deviceId = signal(Number(this.route.snapshot.queryParamMap.get('deviceId')) || undefined);
  private router = inject(Router);

  constructor() {
    this.route.queryParamMap.pipe(takeUntilDestroyed()).subscribe((params) => {
      const businessPartnerTypeRaw = params.get('type');
      const businessPartnerType =
        this.parseBusinessPartnerType(businessPartnerTypeRaw) ?? BusinessPartnerType.Person;

      if (businessPartnerTypeRaw !== businessPartnerType) {
        this.selectType(businessPartnerType);
      }
    });
  }

  selectType(type: BusinessPartnerType): void {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { type },
      queryParamsHandling: 'merge',
      replaceUrl: true,
    });
  }

  private parseBusinessPartnerType(value: string | null): BusinessPartnerType | undefined {
    return this.businessPartnerTypes.find((type) => type.toLowerCase() === value?.toLowerCase());
  }
}
