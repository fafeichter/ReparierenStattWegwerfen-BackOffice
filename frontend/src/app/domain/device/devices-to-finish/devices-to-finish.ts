import {
  Component,
  computed,
  DestroyRef,
  inject,
  linkedSignal,
  OnInit,
  signal,
} from '@angular/core';
import { DeviceSearchControllerService, DeviceToFinishDto } from '@api/device';
import { ClrBadge, ClrDatagridModule, ClrIcon, ClrIconModule } from '@clr/angular';
import { OrElsePipe } from '../../../pipes/or-else-pipe';
import { RouterLink } from '@angular/router';
import { StompService } from '../../../websocket/stomp-service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DeviceToFinishComparator } from './device-to-finish-comparator';

@Component({
  imports: [ClrDatagridModule, OrElsePipe, RouterLink, ClrIcon, ClrBadge, ClrIconModule],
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
  protected readonly devicesToFinish = linkedSignal<DeviceToFinishDto[]>(() =>
    this.devicesResource.hasValue() ? this.devicesResource.value() : [],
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

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<DeviceToFinishDto>('/topic/devices/to-finish')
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
