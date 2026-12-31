import { Component, DestroyRef, inject, input, linkedSignal, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DeviceBaseDetailsResponse, DeviceHardwareControllerService } from '@api/device';
import { ClrInputModule } from '@clr/angular';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { OrElsePipe } from '../../../../../pipes/or-else-pipe';
import { Autofocus } from '../../../../../clarity-addons/input/autofocus';
import { DeviceSerialNumber } from '../../../device-serial-number.directive';
import { StompService } from '../../../../../websocket/stomp-service';

@Component({
  imports: [ClrInputModule, ReactiveFormsModule, OrElsePipe, Autofocus, DeviceSerialNumber],
  selector: 'app-serial-number',
  styleUrl: './serial-number.css',
  templateUrl: './serial-number.html',
})
export class SerialNumber implements OnInit {
  readonly deviceId = input.required<number>();
  readonly device = input.required<DeviceBaseDetailsResponse | undefined>();
  readonly serialNumber = linkedSignal<string | undefined>(() => this.device()?.serialNumber);
  serialNumberEditModeActive = signal<boolean>(false);
  serialNumberForm = new FormGroup({
    newSerialNumber: new FormControl<string | null>(null, [
      Validators.required,
      Validators.minLength(10),
      Validators.maxLength(12),
      Validators.pattern(/^[A-Z0-9]*$/),
    ]),
  });
  private hardwareApi = inject(DeviceHardwareControllerService);
  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<string | null>(`/topic/devices/${this.deviceId()}/serial-number`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((serialNumber) => {
        this.serialNumber.set(serialNumber ?? undefined);
      });
  }

  activateSerialNumberEditMode() {
    this.serialNumberEditModeActive.set(true);
    this.serialNumberForm.patchValue({
      newSerialNumber: this.serialNumber(),
    });
  }

  changeSerialNumber() {
    const newSerialNumber = this.serialNumberForm.controls.newSerialNumber.value!.trim();
    this.hardwareApi
      .updateSerialNumber(this.deviceId(), { serialNumber: newSerialNumber })
      .subscribe(() => {
        this.serialNumberEditModeActive.set(false);
      });
  }
}
