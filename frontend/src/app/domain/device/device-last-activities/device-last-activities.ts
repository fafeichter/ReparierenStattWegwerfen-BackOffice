import { Component, DestroyRef, inject, linkedSignal, OnInit } from '@angular/core';
import { ClrCardModule, ClrIcon } from '@clr/angular';
import { DatePipe } from '@angular/common';
import { DeviceActivityControllerService, DeviceLastActivityResponse } from '@api/device';
import { RouterLink } from '@angular/router';
import { StompService } from '../../../websocket/stomp-service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

const PAGE_SIZE = 7;

@Component({
  imports: [ClrCardModule, ClrIcon, DatePipe, RouterLink],
  selector: 'app-device-last-activities',
  styleUrl: './device-last-activities.css',
  templateUrl: './device-last-activities.html',
})
export class DeviceLastActivities implements OnInit {
  private readonly lastActivitiesResource = inject(
    DeviceActivityControllerService,
  ).getLastActivitiesResource(() => ({ page: { page: 0, size: PAGE_SIZE } }));

  // Seeded from the resource; writable so websocket updates can modify it locally.
  readonly deviceLastActivities = linkedSignal<DeviceLastActivityResponse[] | undefined>(() =>
    this.lastActivitiesResource.hasValue() ? this.lastActivitiesResource.value() : undefined,
  );

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<DeviceLastActivityResponse>(`/topic/devices/lastactivity`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((newActivity) => this.applyActivity(newActivity));
  }

  private applyActivity(newActivity: DeviceLastActivityResponse): void {
    this.deviceLastActivities.update((currentActivities) => {
      // Initial load not finished yet: ignore, the loaded data will include it.
      if (!currentActivities) {
        return currentActivities;
      }

      // Drop any existing entry of the same device (if present), then put the new one on top.
      // - device already listed: it moves to the top, list length stays the same
      // - new device: it is added on top and the oldest (last) entry falls off via slice
      return [
        newActivity,
        ...currentActivities.filter((activity) => activity.deviceId !== newActivity.deviceId),
      ].slice(0, PAGE_SIZE);
    });
  }
}
