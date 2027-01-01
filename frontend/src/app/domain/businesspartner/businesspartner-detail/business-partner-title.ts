import { inject } from '@angular/core';
import { ActivatedRouteSnapshot } from '@angular/router';
import { combineLatest, map, Observable, shareReplay, startWith } from 'rxjs';
import {
  BusinessPartnerCompanyDetailResponse,
  BusinessPartnerControllerService,
  BusinessPartnerDetailResponse,
  BusinessPartnerNameResponse,
} from '@api/businesspartner';
import { TitleFn } from '../../../layout/route-title.service';
import { StompService } from '../../../websocket/stomp-service';

/**
 * One request per navigation: the text title (browser tab + breadcrumb) and the header
 * component get the same snapshot, so they share one cached request per snapshot,
 * the same idea as the cache in RouteTitleService.
 */
const cache = new WeakMap<ActivatedRouteSnapshot, Observable<BusinessPartnerDetailResponse>>();

export const businessPartnerTitle: TitleFn = (route) => {
  const businessPartnerId = Number(route.paramMap.get('businessPartnerId'));
  const details$ = loadBusinessPartnerDetails(inject(BusinessPartnerControllerService), route);
  const changedName$ = inject(StompService)
    .stream<BusinessPartnerNameResponse>(`/topic/businesspartner/${businessPartnerId}/name`)
    .pipe(startWith(undefined));

  return combineLatest([details$, changedName$]).pipe(
    map(([businessPartner, changedName]) => {
      if (businessPartner.type === BusinessPartnerCompanyDetailResponse.TypeEnum.Company) {
        return businessPartner.name;
      }

      const { firstName, lastName } = changedName ?? businessPartner;

      return [firstName, lastName].filter(Boolean).join(' ');
    }),
  );
};

export function loadBusinessPartnerDetails(
  api: BusinessPartnerControllerService,
  route: ActivatedRouteSnapshot,
): Observable<BusinessPartnerDetailResponse> {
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
