import { Component, computed, inject, input } from '@angular/core';
import { ClrCardModule, ClrIcon } from '@clr/angular';
import { NavItem } from '../../clarity-addons/scrollspy/scrollspy';
import { OrElsePipe } from '../../pipes/or-else-pipe';
import { SystemInfoControllerService } from '@api/application';

@Component({
  imports: [ClrCardModule, ClrIcon, OrElsePipe],
  selector: 'app-ai-models',
  styleUrl: './ai-models.css',
  templateUrl: './ai-models.html',
})
export class AiModels {
  navItem = input.required<NavItem>();

  private readonly systemInfoResource = inject(SystemInfoControllerService).getSystemInfoResource();
  readonly backendSystemInfo = computed(() =>
    this.systemInfoResource.hasValue() ? this.systemInfoResource.value() : undefined,
  );
}
