import {
  Component,
  computed,
  DestroyRef,
  inject,
  linkedSignal,
  OnInit,
  signal,
} from '@angular/core';
import { DeviceOrderedDto, DeviceSearchControllerService } from '@api/device';
import { ClrBadge, ClrDatagridModule, ClrIcon, ClrIconModule } from '@clr/angular';
import { DatePipe } from '@angular/common';
import { OrElsePipe } from '../../../pipes/or-else-pipe';
import { RouterLink } from '@angular/router';
import { StompService } from '../../../websocket/stomp-service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DeviceOrderedComparator } from './device-ordered-comparator';

@Component({
  imports: [ClrDatagridModule, DatePipe, OrElsePipe, RouterLink, ClrIcon, ClrBadge, ClrIconModule],
  selector: 'app-devices-ordered',
  styleUrl: './devices-ordered.css',
  templateUrl: './devices-ordered.html',
})
export class DevicesOrdered implements OnInit {
  protected readonly visibleRowCount = 10;
  protected readonly expanded = signal(false);
  protected readonly devicesResource = inject(
    DeviceSearchControllerService,
  ).getDevicesOrderedResource();
  // Seeded from the resource; writable so websocket updates can modify it locally.
  protected readonly devicesOrdered = linkedSignal<DeviceOrderedDto[]>(() =>
    this.devicesResource.hasValue() ? this.devicesResource.value() : [],
  );
  protected readonly hiddenRowCount = computed(() =>
    Math.max(0, this.devicesOrdered().length - this.visibleRowCount),
  );
  // only the first rows are rendered until the user expands the list
  protected readonly visibleDevicesOrdered = computed(() =>
    this.expanded() ? this.devicesOrdered() : this.devicesOrdered().slice(0, this.visibleRowCount),
  );

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<DeviceOrderedDto>('/topic/devices/ordered')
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
