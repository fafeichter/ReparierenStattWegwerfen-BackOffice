import { Component, computed, inject, input, linkedSignal } from '@angular/core';
import { DeviceControllerService, NamedIdResponse } from '@api/device';
import {
  ClrAlertModule,
  ClrCardModule,
  ClrCommonFormsModule,
  ClrIcon,
  ClrInputModule,
  ClrNumberInputModule,
  ClrSelectModule,
} from '@clr/angular';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { NavItem } from '../../../../clarity-addons/scrollspy/scrollspy';
import { Hardware } from './hardware/hardware';
import { Model } from './model/model';
import { Status } from './status/status';
import { Grade } from './grade/grade';
import { SerialNumber } from './serial-number/serial-number';
import { Battery } from './battery/battery';
import { Tags } from './tags/tags';

@Component({
  selector: 'app-device',
  imports: [
    ClrIcon,
    ClrCommonFormsModule,
    FormsModule,
    ReactiveFormsModule,
    ClrInputModule,
    ClrNumberInputModule,
    ClrSelectModule,
    ClrAlertModule,
    ClrCardModule,
    Hardware,
    Model,
    Status,
    Grade,
    SerialNumber,
    Battery,
    Tags,
  ],
  templateUrl: './device.html',
  styleUrl: './device.css',
})
export class Device {
  deviceId = input.required<number>();
  navItem = input.required<NavItem>();

  private readonly deviceResource = inject(DeviceControllerService).getDeviceBaseDetailsResource(
    () => ({ deviceId: this.deviceId() }),
  );

  readonly device = computed(() =>
    this.deviceResource.hasValue() ? this.deviceResource.value() : undefined,
  );

  readonly status = linkedSignal<NamedIdResponse | undefined>(() => this.device()?.status);
}
