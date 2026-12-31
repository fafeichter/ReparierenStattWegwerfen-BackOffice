import { Component, DestroyRef, inject, input, model, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ClrCommonFormsModule, ClrIcon, ClrLabel } from '@clr/angular';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { DeviceStatusControllerService, NamedIdResponse } from '@api/device';
import { StatusChangedModal } from '../../selling/status-changed-modal/status-changed-modal';
import { StompService } from '../../../../../websocket/stomp-service';

@Component({
  imports: [ClrCommonFormsModule, ClrIcon, ClrLabel, ReactiveFormsModule, StatusChangedModal],
  selector: 'app-status',
  styleUrl: './status.css',
  templateUrl: './status.html',
})
export class Status implements OnInit {
  readonly deviceId = input.required<number>();
  readonly status = model.required<NamedIdResponse | undefined>();

  deviceStatus = signal<NamedIdResponse[]>([]);
  statusEditModeActive = signal<boolean>(false);
  statusSellingModeActive = signal<boolean>(false);
  statusForm = new FormGroup({
    newStatusId: new FormControl<number | null>(null, [Validators.required]),
  });
  private statusApi = inject(DeviceStatusControllerService);
  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<NamedIdResponse>(`/topic/devices/${this.deviceId()}/status`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((status) => {
        this.status.set(status);
      });
  }

  activateStatusEditMode() {
    this.statusEditModeActive.set(true);
    this.statusForm.patchValue({
      newStatusId: this.status()?.id,
    });

    this.statusApi.getAllNonSystemStatus().subscribe((data) => {
      this.deviceStatus.set(data);
    });
  }

  changeStatus() {
    const newStatusId = Number(this.statusForm.controls.newStatusId.value!);
    this.statusApi.updateStatus(this.deviceId(), { statusId: newStatusId }).subscribe(() => {
      this.statusEditModeActive.set(false);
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
