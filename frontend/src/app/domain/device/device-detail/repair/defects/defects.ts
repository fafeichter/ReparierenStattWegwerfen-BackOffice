import { Component, DestroyRef, inject, input, linkedSignal, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ClrIcon, ClrLabel } from '@clr/angular';
import { OrElsePipe } from '../../../../../pipes/or-else-pipe';
import { DeviceDefectsControllerService, DeviceDefectsDetailsResponse } from '@api/device';
import { DefectsModal } from './defects-modal/defects-modal';
import { StompService } from '../../../../../websocket/stomp-service';

@Component({
  imports: [ClrIcon, ClrLabel, OrElsePipe, DefectsModal],
  selector: 'app-defects',
  styleUrl: './defects.css',
  templateUrl: './defects.html',
})
export class Defects implements OnInit {
  deviceId = input.required<number>();
  isSubmitting = signal<boolean>(false);

  modalOpen = signal<boolean>(false);

  private defectsApi = inject(DeviceDefectsControllerService);
  private readonly deviceDefectsResource = this.defectsApi.getDeviceDefectDetailsResource(() => ({
    deviceId: this.deviceId(),
  }));
  readonly deviceDefects = linkedSignal<DeviceDefectsDetailsResponse | undefined>(() =>
    this.deviceDefectsResource.hasValue() ? this.deviceDefectsResource.value() : undefined,
  );

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<DeviceDefectsDetailsResponse>(`/topic/devices/${this.deviceId()}/defects`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((deviceDefects) => {
        this.deviceDefects.set(deviceDefects);
      });
  }

  confirmReportedDefect() {
    this.defectsApi.confirmReportedDefect(this.deviceId()).subscribe();
  }
}
