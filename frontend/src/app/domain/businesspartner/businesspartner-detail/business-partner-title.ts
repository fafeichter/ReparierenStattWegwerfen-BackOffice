import { inject } from '@angular/core';
import { ActivatedRouteSnapshot } from '@angular/router';
import { map, Observable, shareReplay } from 'rxjs';
import {
  BusinessPartnerCompanyDetailDto,
  BusinessPartnerControllerService,
  BusinessPartnerDetailDto,
} from '@api/businesspartner';
import { TitleFn } from '../../../layout/route-title.service';

/**
 * One request per navigation: the text title (browser tab + breadcrumb) and the header
 * component get the same snapshot, so they share one cached request per snapshot,
 * the same idea as the cache in RouteTitleService.
 */
const cache = new WeakMap<ActivatedRouteSnapshot, Observable<BusinessPartnerDetailDto>>();

export const businessPartnerTitle: TitleFn = (route) =>
  loadBusinessPartnerDetails(inject(BusinessPartnerControllerService), route).pipe(
    map(function (businessPartner: BusinessPartnerDetailDto): string {
      return businessPartner.type === BusinessPartnerCompanyDetailDto.TypeEnum.Company
        ? businessPartner.name
        : [businessPartner.firstName, businessPartner.lastName].filter(Boolean).join(' ');
    }),
  );

export function loadBusinessPartnerDetails(
  api: BusinessPartnerControllerService,
  route: ActivatedRouteSnapshot,
): Observable<BusinessPartnerDetailDto> {
  let details = cache.get(route);

  if (!details) {
    const businessPartnerId = Number(route.paramMap.get('businessPartnerId'));
    details = api
      .getBusinessPartnerDetails(businessPartnerId)
      .pipe(shareReplay({ bufferSize: 1, refCount: false }));
    cache.set(route, details);
  }

  return details;
}
