import { Component, computed, inject, input, output, signal } from '@angular/core';
import { DeviceBaseDetailsResponse, DeviceHardwareControllerService } from '@api/device';
import { ClrInputModule } from '@clr/angular';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { OrElsePipe } from '../../../../../pipes/or-else-pipe';
import { Autofocus } from '../../../../../clarity-addons/input/autofocus';
import { DeviceSerialNumber } from '../../../device-serial-number.directive';

@Component({
  imports: [ClrInputModule, ReactiveFormsModule, OrElsePipe, Autofocus, DeviceSerialNumber],
  selector: 'app-serial-number',
  styleUrl: './serial-number.css',
  templateUrl: './serial-number.html',
})
export class SerialNumber {
  readonly device = input.required<DeviceBaseDetailsResponse | undefined>();
  readonly deviceId = computed(() => this.device()?.deviceId as number);
  readonly changed = output();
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

  activateSerialNumberEditMode() {
    this.serialNumberEditModeActive.set(true);
    this.serialNumberForm.patchValue({
      newSerialNumber: this.device()?.serialNumber,
    });
  }

  changeSerialNumber() {
    const newSerialNumber = this.serialNumberForm.controls.newSerialNumber.value!.trim();
    this.hardwareApi
      .updateSerialNumber(this.deviceId(), { serialNumber: newSerialNumber })
      .subscribe(() => {
        this.serialNumberEditModeActive.set(false);
        this.changed.emit();
      });
  }
}
