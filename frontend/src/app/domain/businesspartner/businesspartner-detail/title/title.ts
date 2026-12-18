import { Component, computed, inject, input } from '@angular/core';
import { ActivatedRouteSnapshot } from '@angular/router';
import {
  BusinessPartnerCompanyDetailResponse,
  BusinessPartnerControllerService,
  BusinessPartnerPersonDetailResponse,
} from '@api/businesspartner';
import { ClrIcon, ClrLabel } from '@clr/angular';
import { BUSINESS_PARTNER_ICONS } from '../../businesspartner-icons';

@Component({
  imports: [ClrLabel, ClrIcon],
  selector: 'app-business-partner-page-title',
  styleUrl: './title.css',
  templateUrl: './title.html',
})
export class BusinessPartnerPageTitle {
  readonly route = input.required<ActivatedRouteSnapshot>();

  protected readonly businessPartnerResource = inject(
    BusinessPartnerControllerService,
  ).getBusinessPartnerDetailsResource(() => ({
    businessPartnerId: Number(this.route().paramMap.get('businessPartnerId')),
  }));

  readonly businessPartner = computed(() =>
    this.businessPartnerResource.hasValue() ? this.businessPartnerResource.value() : undefined,
  );
  protected readonly BusinessPartnerCompanyDetailResponse = BusinessPartnerCompanyDetailResponse;
  protected readonly BusinessPartnerPersonDetailResponse = BusinessPartnerPersonDetailResponse;
  protected readonly BUSINESS_PARTNER_ICONS = BUSINESS_PARTNER_ICONS;
}
