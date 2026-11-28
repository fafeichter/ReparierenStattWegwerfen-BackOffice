import { Component, computed, inject, input } from '@angular/core';
import { ActivatedRouteSnapshot } from '@angular/router';
import {
  BusinessPartnerCompanyDetailDto,
  BusinessPartnerControllerService,
} from '@api/businesspartner';
import { ClrLabel } from '@clr/angular';

@Component({
  imports: [ClrLabel],
  selector: 'app-title',
  styleUrl: './title.css',
  templateUrl: './title.html',
})
export class Title {
  readonly route = input.required<ActivatedRouteSnapshot>();

  protected readonly businessPartnerResource = inject(
    BusinessPartnerControllerService,
  ).getBusinessPartnerDetailsResource(() => ({
    businessPartnerId: Number(this.route().paramMap.get('businessPartnerId')),
  }));

  readonly businessPartner = computed(() =>
    this.businessPartnerResource.hasValue() ? this.businessPartnerResource.value() : undefined,
  );
  protected readonly BusinessPartnerCompanyDetailDto = BusinessPartnerCompanyDetailDto;
}
