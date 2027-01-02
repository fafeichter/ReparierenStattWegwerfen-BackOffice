import {
  Component,
  computed,
  DestroyRef,
  inject,
  linkedSignal,
  LOCALE_ID,
  OnInit,
  signal,
} from '@angular/core';
import { DeviceOrderedResponse, DeviceSearchControllerService } from '@api/device';
import { ClrDatagridModule, ClrIcon } from '@clr/angular';
import { DatePipe } from '@angular/common';
import { OrElsePipe } from '../../../pipes/or-else-pipe';
import { RouterLink } from '@angular/router';
import { DeviceListHeader } from '../device-list-header/device-list-header';
import { formatDateRange } from '../device-list-header/date-range';
import { StompService } from '../../../websocket/stomp-service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DeviceOrderedComparator } from './device-ordered-comparator';

@Component({
  imports: [ClrDatagridModule, DatePipe, OrElsePipe, RouterLink, ClrIcon, DeviceListHeader],
  selector: 'app-devices-ordered',
  styleUrl: './devices-ordered.css',
  templateUrl: './devices-ordered.html',
})
export class DevicesOrdered implements OnInit {
  // Seeded from the resource; writable so websocket updates can modify it locally.
  protected readonly devicesOrdered = linkedSignal<DeviceOrderedResponse[]>(() =>
    this.devicesResource.hasValue() ? this.devicesResource.value().devices : [],
  );
  protected readonly visibleRowCount = 10;
  protected readonly expanded = signal(false);
  protected readonly devicesResource = inject(
    DeviceSearchControllerService,
  ).getDevicesOrderedResource();
  protected readonly totalCost = linkedSignal<number>(() =>
    this.devicesResource.hasValue() ? this.devicesResource.value().totalCost : 0,
  );
  private readonly locale = inject(LOCALE_ID);
  protected readonly hiddenRowCount = computed(() =>
    Math.max(0, this.devicesOrdered().length - this.visibleRowCount),
  );
  // only the first rows are rendered until the user expands the list
  protected readonly visibleDevicesOrdered = computed(() =>
    this.expanded() ? this.devicesOrdered() : this.devicesOrdered().slice(0, this.visibleRowCount),
  );
  protected readonly subtitle = computed(() =>
    formatDateRange(
      this.devicesOrdered().map((device) => device.buyingDate),
      this.locale,
    ),
  );

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<number>('/topic/devices/ordered/total-cost')
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((totalCost) => this.totalCost.set(totalCost));

    this.webSocket
      .stream<DeviceOrderedResponse>('/topic/devices/ordered')
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((newDevice) => {
        this.devicesOrdered.update((currentDevices) =>
          [...currentDevices, newDevice].sort(DeviceOrderedComparator.compare),
        );
      });

    this.webSocket
      .stream<number>('/topic/devices/ordered!')
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((deviceIdNotOrderedAnymore) => {
        this.devicesOrdered.update((currentDevices) =>
          currentDevices.filter((device) => device.deviceId !== deviceIdNotOrderedAnymore),
        );
      });
  }
}
