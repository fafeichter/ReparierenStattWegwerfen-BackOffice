import { Component, DestroyRef, inject, input, linkedSignal, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import {
  BatteryHealthRequest,
  DeviceBaseDetailsResponse,
  DeviceBatteryHealthControllerService,
  DeviceBatteryHealthResponse,
  DeviceBatteryStatusControllerService,
  NamedIdResponse,
} from '@api/device';
import { OrElsePipe } from '../../../../../pipes/or-else-pipe';
import { ClrIcon, ClrInputModule, ClrLabel } from '@clr/angular';
import { Autofocus } from '../../../../../clarity-addons/input/autofocus';
import { StompService } from '../../../../../websocket/stomp-service';

@Component({
  imports: [OrElsePipe, ClrIcon, ReactiveFormsModule, ClrInputModule, Autofocus, ClrLabel],
  selector: 'app-battery',
  styleUrl: './battery.css',
  templateUrl: './battery.html',
})
export class Battery implements OnInit {
  readonly deviceId = input.required<number>();
  readonly device = input.required<DeviceBaseDetailsResponse | undefined>();
  readonly batteryHealth = linkedSignal<DeviceBatteryHealthResponse>(() => ({
    maximumCapacity: this.device()?.batteryMaximumCapacity,
    cycleCount: this.device()?.batteryCycleCount,
  }));
  readonly batteryStatus = linkedSignal<NamedIdResponse | undefined>(
    () => this.device()?.batteryStatus,
  );
  deviceBatteryStatus = signal<NamedIdResponse[]>([]);
  batteryEditModeActive = signal<boolean>(false);
  batteryStatusEditModeActive = signal<boolean>(false);
  batteryForm = new FormGroup({
    newMaximumCapacity: new FormControl<number | null>(null, [
      Validators.min(0),
      Validators.max(100),
    ]),
    newCycleCount: new FormControl<number | null>(null, [Validators.min(1)]),
  });
  batteryStatusForm = new FormGroup({
    newBatteryStatusId: new FormControl<number | null>(null, [Validators.required]),
  });
  private batteryStatusApi = inject(DeviceBatteryStatusControllerService);
  private batteryHealthApi = inject(DeviceBatteryHealthControllerService);
  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<DeviceBatteryHealthResponse>(`/topic/devices/${this.deviceId()}/battery-health`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((batteryHealth) => {
        this.batteryHealth.set(batteryHealth);
      });

    this.webSocket
      .stream<NamedIdResponse | null>(`/topic/devices/${this.deviceId()}/battery-status`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((batteryStatus) => {
        this.batteryStatus.set(batteryStatus ?? undefined);
      });
  }

  activateBatteryEditMode() {
    this.batteryEditModeActive.set(true);
    this.batteryForm.patchValue({
      newCycleCount: this.batteryHealth().cycleCount,
      newMaximumCapacity: this.batteryHealth().maximumCapacity,
    });
  }

  changeBattery() {
    const newBatteryHealth: BatteryHealthRequest = {
      cycleCount: this.batteryForm.controls.newCycleCount.value!,
      maximumCapacity: this.batteryForm.controls.newMaximumCapacity.value!,
    };

    this.batteryHealthApi.updateBattery(this.deviceId(), newBatteryHealth).subscribe(() => {
      this.batteryEditModeActive.set(false);
    });
  }

  activateBatteryStatusEditMode() {
    this.batteryStatusEditModeActive.set(true);
    this.batteryStatusForm.patchValue({
      newBatteryStatusId: this.batteryStatus()?.id || null,
    });

    this.batteryStatusApi.getAllBatteryStatus().subscribe((data) => {
      this.deviceBatteryStatus.set(data);
    });
  }

  changeBatteryStatus() {
    const newBatteryStatusId = Number(this.batteryStatusForm.controls.newBatteryStatusId.value!);
    this.batteryStatusApi
      .updateBatteryStatus(this.deviceId(), {
        batteryStatusId: newBatteryStatusId,
      })
      .subscribe(() => {
        this.batteryStatusEditModeActive.set(false);
      });
  }
}
