import { Component, computed, inject, input } from '@angular/core';
import { ClrCardModule, ClrIcon } from '@clr/angular';
import { NavItem } from '../../clarity-addons/scrollspy/scrollspy';
import { SystemInfoControllerService } from '@api/application';

@Component({
  imports: [ClrCardModule, ClrIcon],
  selector: 'app-backend',
  styleUrl: './backend.css',
  templateUrl: './backend.html',
})
export class Backend {
  navItem = input.required<NavItem>();

  private readonly systemInfoResource = inject(SystemInfoControllerService).getSystemInfoResource();
  readonly backendSystemInfo = computed(() =>
    this.systemInfoResource.hasValue() ? this.systemInfoResource.value() : undefined,
  );
}
