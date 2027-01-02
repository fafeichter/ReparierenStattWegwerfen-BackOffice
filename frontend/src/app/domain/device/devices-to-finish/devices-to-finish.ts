import {
  Component,
  computed,
  DestroyRef,
  inject,
  linkedSignal,
  OnInit,
  signal,
} from '@angular/core';
import { DeviceSearchControllerService, DeviceToFinishResponse } from '@api/device';
import { ClrDatagridModule, ClrIcon } from '@clr/angular';
import { OrElsePipe } from '../../../pipes/or-else-pipe';
import { RouterLink } from '@angular/router';
import { DeviceListHeader } from '../device-list-header/device-list-header';
import { StompService } from '../../../websocket/stomp-service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DeviceToFinishComparator } from './device-to-finish-comparator';

@Component({
  imports: [ClrDatagridModule, OrElsePipe, RouterLink, ClrIcon, DeviceListHeader],
  selector: 'app-devices-to-finish',
  styleUrl: './devices-to-finish.css',
  templateUrl: './devices-to-finish.html',
})
export class DevicesToFinish implements OnInit {
  protected readonly visibleRowCount = 10;
  protected readonly expanded = signal(false);
  protected readonly devicesResource = inject(
    DeviceSearchControllerService,
  ).getDevicesToFinishResource();
  // Seeded from the resource; writable so websocket updates can modify it locally.
  protected readonly devicesToFinish = linkedSignal<DeviceToFinishResponse[]>(() =>
    this.devicesResource.hasValue() ? this.devicesResource.value().devices : [],
  );
  protected readonly totalCost = linkedSignal<number>(() =>
    this.devicesResource.hasValue() ? this.devicesResource.value().totalCost : 0,
  );
  protected readonly hiddenRowCount = computed(() =>
    Math.max(0, this.devicesToFinish().length - this.visibleRowCount),
  );
  // only the first rows are rendered until the user expands the list
  protected readonly visibleDevicesToFinish = computed(() =>
    this.expanded()
      ? this.devicesToFinish()
      : this.devicesToFinish().slice(0, this.visibleRowCount),
  );

  protected readonly subtitle = computed(() => {
    const countByStatus = new Map<string, number>();
    for (const { status } of this.devicesToFinish()) {
      const name = status?.name ?? '-';
      countByStatus.set(name, (countByStatus.get(name) ?? 0) + 1);
    }

    return Array.from(countByStatus, ([name, count]) => `${count} ${name}`).join(' · ');
  });

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<number>('/topic/devices/to-finish/total-cost')
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((totalCost) => this.totalCost.set(totalCost));

    this.webSocket
      .stream<DeviceToFinishResponse>('/topic/devices/to-finish')
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((newDeviceToFinish) => {
        this.devicesToFinish.update((currentDevices) =>
          // Remove an existing entry of the same device, add the new one and re-apply the order.
          [
            ...currentDevices.filter((device) => device.deviceId !== newDeviceToFinish.deviceId),
            newDeviceToFinish,
          ].sort(DeviceToFinishComparator.compare),
        );
      });

    this.webSocket
      .stream<number>('/topic/devices/to-finish!')
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((deviceIdNotToFinishdAnymore) => {
        this.devicesToFinish.update((currentDevices) =>
          currentDevices.filter((device) => device.deviceId !== deviceIdNotToFinishdAnymore),
        );
      });
  }
}
