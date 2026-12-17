import { Component, computed, inject, input, output, signal } from '@angular/core';
import { ClrCommonFormsModule, ClrIcon, ClrLabel } from '@clr/angular';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import {
  DeviceBaseDetailsResponse,
  DeviceStatusControllerService,
  NamedIdResponse,
} from '@api/device';
import { StatusChangedModal } from '../../selling/status-changed-modal/status-changed-modal';

@Component({
  imports: [ClrCommonFormsModule, ClrIcon, ClrLabel, ReactiveFormsModule, StatusChangedModal],
  selector: 'app-status',
  styleUrl: './status.css',
  templateUrl: './status.html',
})
export class Status {
  readonly device = input.required<DeviceBaseDetailsResponse | undefined>();
  readonly deviceId = computed(() => this.device()?.deviceId as number);
  readonly changed = output();

  deviceStatus = signal<NamedIdResponse[]>([]);
  statusEditModeActive = signal<boolean>(false);
  statusSellingModeActive = signal<boolean>(false);
  statusForm = new FormGroup({
    newStatusId: new FormControl<number | null>(null, [Validators.required]),
  });
  private statusApi = inject(DeviceStatusControllerService);

  activateStatusEditMode() {
    this.statusEditModeActive.set(true);
    this.statusForm.patchValue({
      newStatusId: this.device()?.status.id,
    });

    this.statusApi.getAllNonSystemStatus().subscribe((data) => {
      this.deviceStatus.set(data);
    });
  }

  changeStatus() {
    const newStatusId = Number(this.statusForm.controls.newStatusId.value!);
    this.statusApi.updateStatus(this.deviceId(), { statusId: newStatusId }).subscribe(() => {
      this.statusEditModeActive.set(false);
      this.changed.emit();
    });
  }

  statusSelected($event: Event) {
    const selectedId = Number(($event.target as HTMLSelectElement).value);

    if (selectedId === 6) {
      this.statusSellingModeActive.set(true);
    } else {
      this.statusSellingModeActive.set(false);
    }
  }
}
