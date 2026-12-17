import { Directive, inject } from '@angular/core';
import { NgControl } from '@angular/forms';

@Directive({
  selector: '[deviceSerialNumber]',
  host: { '(input)': 'onInputChange($event)' },
})
export class DeviceSerialNumber {
  private control = inject(NgControl);

  onInputChange(event: Event) {
    const serialNumberInput = event.target as HTMLInputElement;

    // Remove non-alphanumeric characters and convert to uppercase
    const sanitized = serialNumberInput.value.replace(/[^a-zA-Z0-9]/g, '').toUpperCase();

    if (serialNumberInput.value !== sanitized) {
      serialNumberInput.value = sanitized;

      if (this.control && this.control.control) {
        this.control.control.setValue(sanitized, { emitEvent: false });
      }
    }
  }
}
