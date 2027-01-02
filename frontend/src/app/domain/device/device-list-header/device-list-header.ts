import { CurrencyPipe } from '@angular/common';
import { Component, input } from '@angular/core';

@Component({
  imports: [CurrencyPipe],
  selector: 'app-device-list-header',
  styleUrl: './device-list-header.css',
  templateUrl: './device-list-header.html',
})
export class DeviceListHeader {
  count = input.required<number>();
  label = input.required<string>();
  subtitle = input.required<string>();
  totalCost = input.required<number>();
}
