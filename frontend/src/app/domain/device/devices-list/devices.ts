import { Component, computed, effect, inject, linkedSignal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { DeviceSearchControllerService, PagedModelDeviceResponse } from '@api/device';
import {
  ClrCheckboxModule,
  ClrDatagridModule,
  ClrDatagridStateInterface,
  ClrLabel,
} from '@clr/angular';
import { pageFrom, pageSizeFrom } from '../../../clarity-addons/datagrid/page-params';
import { OrElsePipe } from '../../../pipes/or-else-pipe';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { ActivatedRoute, Params, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-devices',
  imports: [
    ClrDatagridModule,
    OrElsePipe,
    DatePipe,
    RouterLink,
    ClrLabel,
    ClrCheckboxModule,
    FormsModule,
    CurrencyPipe,
  ],
  templateUrl: './devices.html',
  styleUrl: './devices.css',
})
export class Devices {
  protected readonly PAGE_SIZES = [10, 25, 100, 500];
  protected readonly lastPage = computed(() => this.devicesPage()?.page?.totalPages ?? this.page());
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly queryParams = toSignal(this.route.queryParamMap, { requireSync: true });
  protected readonly page = computed(() => pageFrom(this.queryParams()));
  protected readonly pageSize = computed(() =>
    pageSizeFrom(this.queryParams(), this.PAGE_SIZES, 25),
  );

  // re-requested automatically whenever page, page size or the inactive toggle changes
  private readonly devicesResource = inject(DeviceSearchControllerService).searchResource(() => ({
    page: { page: this.page() - 1, size: this.pageSize() },
    includeInactiveDevices: this.showInactiveDevices(),
  }));
  // keeps the last page while the next one loads, so the pagination does not jump back
  private readonly devicesPage = linkedSignal<
    PagedModelDeviceResponse | undefined,
    PagedModelDeviceResponse | undefined
  >({
    source: () => (this.devicesResource.hasValue() ? this.devicesResource.value() : undefined),
    computation: (devicesPage, previous) => devicesPage ?? previous?.value,
  });

  protected readonly devices = computed(() => this.devicesPage()?.content ?? []);
  readonly showInactiveDevices = computed(() => this.queryParams().get('inactive') === 'true');
  protected readonly totalItems = computed(() => this.devicesPage()?.page?.totalElements ?? 0);

  constructor() {
    effect(() => {
      this.queryParams();
      this.updateUrl({
        page: this.page(),
        size: this.pageSize(),
        inactive: this.showInactiveDevices(),
      });
    });
  }

  refresh(dataGridState: ClrDatagridStateInterface): void {
    const pageSize = dataGridState.page!.size ?? this.pageSize();
    const currentPage = dataGridState.page!.current ?? 1;

    this.updateUrl({ page: pageSize === this.pageSize() ? currentPage : 1, size: pageSize });
  }

  toggleInactiveDevices(showInactiveDevices: boolean) {
    this.updateUrl({ page: 1, inactive: showInactiveDevices });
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
