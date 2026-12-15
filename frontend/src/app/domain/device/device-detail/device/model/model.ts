import { Component, input } from '@angular/core';
import { ClrIcon } from '@clr/angular';
import { DeviceBaseDetailsResponse } from '@api/device';
import { RouterLink } from '@angular/router';

@Component({
  imports: [ClrIcon, RouterLink],
  selector: 'app-model',
  styleUrl: './model.css',
  templateUrl: './model.html',
})
export class Model {
  readonly device = input.required<DeviceBaseDetailsResponse | undefined>();
}
