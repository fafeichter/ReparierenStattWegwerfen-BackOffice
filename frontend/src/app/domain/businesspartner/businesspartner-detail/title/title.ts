import {
  Component,
  computed,
  DestroyRef,
  inject,
  input,
  linkedSignal,
  OnInit,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRouteSnapshot } from '@angular/router';
import {
  BusinessPartnerCompanyDetailResponse,
  BusinessPartnerControllerService,
  BusinessPartnerDetailResponse,
  BusinessPartnerNameResponse,
  BusinessPartnerPersonDetailResponse,
} from '@api/businesspartner';
import { ClrIcon, ClrLabel } from '@clr/angular';
import { StompService } from '../../../../websocket/stomp-service';
import { BUSINESS_PARTNER_ICONS } from '../../businesspartner-icons';

@Component({
  imports: [ClrLabel, ClrIcon],
  selector: 'app-business-partner-page-title',
  styleUrl: './title.css',
  templateUrl: './title.html',
})
export class BusinessPartnerPageTitle implements OnInit {
  readonly route = input.required<ActivatedRouteSnapshot>();
  private readonly businessPartnerId = computed(() =>
    Number(this.route().paramMap.get('businessPartnerId')),
  );

  protected readonly businessPartnerResource = inject(
    BusinessPartnerControllerService,
  ).getBusinessPartnerDetailsResource(() => ({ businessPartnerId: this.businessPartnerId() }));

  readonly businessPartner = linkedSignal<BusinessPartnerDetailResponse | undefined>(() =>
    this.businessPartnerResource.hasValue() ? this.businessPartnerResource.value() : undefined,
  );
  protected readonly BusinessPartnerCompanyDetailResponse = BusinessPartnerCompanyDetailResponse;
  protected readonly BusinessPartnerPersonDetailResponse = BusinessPartnerPersonDetailResponse;
  protected readonly BUSINESS_PARTNER_ICONS = BUSINESS_PARTNER_ICONS;

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<BusinessPartnerNameResponse>(
        `/topic/businesspartner/${this.businessPartnerId()}/name`,
      )
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(({ firstName, lastName }) => {
        this.businessPartner.update(
          (businessPartner) => businessPartner && { ...businessPartner, firstName, lastName },
        );
      });
  }
}
