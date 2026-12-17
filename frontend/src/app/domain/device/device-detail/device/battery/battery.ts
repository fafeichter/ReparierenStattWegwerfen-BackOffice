import { Component, computed, inject, input, output, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import {
  BatteryHealthRequest,
  DeviceBaseDetailsResponse,
  DeviceBatteryHealthControllerService,
  DeviceBatteryStatusControllerService,
  NamedIdResponse,
} from '@api/device';
import { OrElsePipe } from '../../../../../pipes/or-else-pipe';
import { ClrIcon, ClrInputModule, ClrLabel } from '@clr/angular';
import { Autofocus } from '../../../../../clarity-addons/input/autofocus';

@Component({
  imports: [OrElsePipe, ClrIcon, ReactiveFormsModule, ClrInputModule, Autofocus, ClrLabel],
  selector: 'app-battery',
  styleUrl: './battery.css',
  templateUrl: './battery.html',
})
export class Battery {
  readonly device = input.required<DeviceBaseDetailsResponse | undefined>();
  readonly deviceId = computed(() => this.device()?.deviceId as number);
  readonly changed = output();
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

  activateBatteryEditMode() {
    this.batteryEditModeActive.set(true);
    this.batteryForm.patchValue({
      newCycleCount: this.device()?.batteryCycleCount,
      newMaximumCapacity: this.device()?.batteryMaximumCapacity,
    });
  }

  changeBattery() {
    const newBatteryHealth: BatteryHealthRequest = {
      cycleCount: this.batteryForm.controls.newCycleCount.value!,
      maximumCapacity: this.batteryForm.controls.newMaximumCapacity.value!,
    };

    this.batteryHealthApi.updateBattery(this.deviceId(), newBatteryHealth).subscribe(() => {
      this.batteryEditModeActive.set(false);
      this.changed.emit();
    });
  }

  activateBatteryStatusEditMode() {
    this.batteryStatusEditModeActive.set(true);
    this.batteryStatusForm.patchValue({
      newBatteryStatusId: this.device()?.batteryStatus?.id || null,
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
        this.changed.emit();
      });
  }
}
