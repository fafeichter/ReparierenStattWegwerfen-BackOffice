import {
  Component,
  computed,
  DestroyRef,
  inject,
  linkedSignal,
  OnInit,
  signal,
} from '@angular/core';
import { DeviceOfferedForSaleResponse, DeviceSearchControllerService } from '@api/device';
import { ClrAlertModule, ClrBadge, ClrDatagridModule, ClrIcon } from '@clr/angular';
import { DatePipe } from '@angular/common';
import { OrElsePipe } from '../../../pipes/or-else-pipe';
import { RouterLink } from '@angular/router';
import { StompService } from '../../../websocket/stomp-service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DeviceOfferedForSaleComparator } from './device-offered-for-sale-comparator';

@Component({
  imports: [ClrAlertModule, ClrDatagridModule, DatePipe, OrElsePipe, RouterLink, ClrIcon, ClrBadge],
  selector: 'app-devices-offered-for-sale',
  styleUrl: './devices-offered-for-sale.css',
  templateUrl: './devices-offered-for-sale.html',
})
export class DevicesOfferedForSale implements OnInit {
  protected readonly visibleRowCount = 10;
  protected readonly expanded = signal(false);
  protected readonly devicesResource = inject(
    DeviceSearchControllerService,
  ).getDevicesOfferedForSaleResource();
  // Seeded from the resource; writable so websocket updates can modify it locally.
  protected readonly devicesOfferedForSale = linkedSignal<DeviceOfferedForSaleResponse[]>(() =>
    this.devicesResource.hasValue() ? this.devicesResource.value() : [],
  );
  protected readonly hiddenRowCount = computed(() =>
    Math.max(0, this.devicesOfferedForSale().length - this.visibleRowCount),
  );
  // only the first rows are rendered until the user expands the list
  protected readonly visibleDevicesOfferedForSale = computed(() =>
    this.expanded()
      ? this.devicesOfferedForSale()
      : this.devicesOfferedForSale().slice(0, this.visibleRowCount),
  );

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<DeviceOfferedForSaleResponse>('/topic/devices/offered-for-sale')
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((newDeviceOfferedForSale) => {
        this.devicesOfferedForSale.update((currentDevices) =>
          // Replace an existing entry of the same device (if any), then re-apply the order.
          [
            ...currentDevices.filter(
              (device) => device.deviceId !== newDeviceOfferedForSale.deviceId,
            ),
            newDeviceOfferedForSale,
          ].sort(DeviceOfferedForSaleComparator.compare),
        );
      });

    this.webSocket
      .stream<number>('/topic/devices/offered-for-sale!')
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((deviceIdNotOfferedForSaleAnymore) => {
        this.devicesOfferedForSale.update((currentDevices) =>
          currentDevices.filter((device) => device.deviceId !== deviceIdNotOfferedForSaleAnymore),
        );
      });
  }
}
