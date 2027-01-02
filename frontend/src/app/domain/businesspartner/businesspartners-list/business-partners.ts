import { Component, computed, effect, inject, linkedSignal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import {
  BusinessPartnerCompanyResponse,
  BusinessPartnerSearchControllerService,
  PagedModelBusinessPartnerResponse,
} from '@api/businesspartner';
import {
  ClrDatagridModule,
  ClrDatagridStateInterface,
  ClrLabel,
  ClrTabsModule,
} from '@clr/angular';
import { ActivatedRoute, Params, Router, RouterLink } from '@angular/router';
import { pageFrom, pageSizeFrom } from '../../../clarity-addons/datagrid/page-params';
import { OrElsePipe } from '../../../pipes/or-else-pipe';

@Component({
  selector: 'app-business-partners',
  imports: [ClrDatagridModule, ClrTabsModule, RouterLink, ClrLabel, OrElsePipe],
  templateUrl: './business-partners.html',
  styleUrl: './business-partners.css',
})
export class BusinessPartners {
  protected readonly PAGE_SIZES = [10, 25, 100, 500];
  protected readonly lastPage = computed(
    () => this.businessPartnersPage()?.page?.totalPages ?? this.page(),
  );
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly queryParams = toSignal(this.route.queryParamMap, { requireSync: true });
  protected readonly page = computed(() => pageFrom(this.queryParams()));
  protected readonly BusinessPartnerCompanyResponse = BusinessPartnerCompanyResponse;
  private readonly businessPartnersResource = inject(
    BusinessPartnerSearchControllerService,
  ).searchResource(() => ({ page: { page: this.page() - 1, size: this.pageSize() } }));
  // keeps the last page while the next one loads, so the pagination does not jump back
  private readonly businessPartnersPage = linkedSignal<
    PagedModelBusinessPartnerResponse | undefined,
    PagedModelBusinessPartnerResponse | undefined
  >({
    source: () =>
      this.businessPartnersResource.hasValue() ? this.businessPartnersResource.value() : undefined,
    computation: (businessPartnersPage, previous) => businessPartnersPage ?? previous?.value,
  });
  readonly businessPartners = computed(() => this.businessPartnersPage()?.content ?? []);
  protected readonly pageSize = computed(() =>
    pageSizeFrom(this.queryParams(), this.PAGE_SIZES, 500),
  );
  protected readonly totalItems = computed(
    () => this.businessPartnersPage()?.page?.totalElements ?? 0,
  );

  constructor() {
    effect(() => {
      this.queryParams();
      this.updateUrl({ page: this.page(), size: this.pageSize() });
    });
  }

  refresh(dataGridState: ClrDatagridStateInterface): void {
    const pageSize = dataGridState.page!.size ?? this.pageSize();
    const currentPage = dataGridState.page!.current ?? 1;

    this.updateUrl({ page: pageSize === this.pageSize() ? currentPage : 1, size: pageSize });
  }

  private updateUrl(queryParams: Params): void {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams,
      queryParamsHandling: 'merge',
      replaceUrl: true,
    });
  }
}
