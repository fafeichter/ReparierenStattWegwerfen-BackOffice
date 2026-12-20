import { Component, computed, inject, input } from '@angular/core';
import { ClrCardModule, ClrIcon } from '@clr/angular';
import { NavItem } from '../../clarity-addons/scrollspy/scrollspy';
import { SystemInfoControllerService } from '@api/system';

@Component({
  imports: [ClrCardModule, ClrIcon],
  selector: 'app-async-events',
  styleUrl: './async-events.css',
  templateUrl: './async-events.html',
})
export class AsyncEvents {
  navItem = input.required<NavItem>();

  private readonly systemInfoResource = inject(SystemInfoControllerService).getSystemInfoResource();
  readonly backendSystemInfo = computed(() =>
    this.systemInfoResource.hasValue() ? this.systemInfoResource.value() : undefined,
  );
}
