import { Component, inject, input, model, output, signal } from '@angular/core';
import {
  ClrCommonFormsModule,
  ClrDatepickerModule,
  ClrInputModule,
  ClrLoadingButtonModule,
  ClrLoadingModule,
  ClrModalModule,
  ClrNumberInputModule,
} from '@clr/angular';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { DeviceSellingControllerService, DeviceSellingRequest } from '@api/device';
import { Autofocus } from '../../../../../clarity-addons/input/autofocus';
import { notInFuture, toIsoDate } from '../../../../../clarity-addons/date/date-input';

@Component({
  imports: [
    ClrModalModule,
    ClrCommonFormsModule,
    ClrDatepickerModule,
    ClrInputModule,
    ClrNumberInputModule,
    DatePipe,
    ReactiveFormsModule,
    Autofocus,
    ClrLoadingModule,
    ClrLoadingButtonModule,
  ],
  selector: 'app-selling-status-changed-modal',
  styleUrl: './status-changed-modal.css',
  templateUrl: './status-changed-modal.html',
})
export class StatusChangedModal {
  deviceId = input.required<number>();
  modalOpen = model.required<boolean>();
  modalCanceled = output<void>();
  isSubmitting = signal<boolean>(false);

  now = new Date();

  private formattedDate = new Intl.DateTimeFormat('de-DE', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
  }).format(this.now);
  form = new FormGroup({
    sellingPrice: new FormControl<number | null>(null, [Validators.required, Validators.min(0.01)]),
    sellingDate: new FormControl<string | null>(this.formattedDate, [
      Validators.required,
      notInFuture,
    ]),
  });
  private deviceSellingControllerService = inject(DeviceSellingControllerService);

  setSellingDetails() {
    this.isSubmitting.set(true);

    const dto: DeviceSellingRequest = {
      sellingPrice: this.form.controls.sellingPrice.value!,
      sellingDate: toIsoDate(this.form.controls.sellingDate.value!),
    };
    this.deviceSellingControllerService.setSellingDetails(this.deviceId(), dto).subscribe(() => {
      this.modalOpen.set(false);
      this.isSubmitting.set(false);
    });
  }
}
