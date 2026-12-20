import { Component, computed, DestroyRef, inject, TemplateRef, viewChild } from '@angular/core';
import { httpResource } from '@angular/common/http';
import { environment } from '../../../../environments/environment';

interface ActuatorHealth {
  status: 'UP' | 'DOWN' | 'OUT_OF_SERVICE' | 'UNKNOWN';
}

const HEALTH_POLL_INTERVAL_MS = 10_000;

@Component({
  selector: 'app-backend-down-alert',
  styleUrl: './backend-down-alert.css',
  templateUrl: './backend-down-alert.html',
})
export class BackendDownAlert {
  readonly content = viewChild.required<TemplateRef<unknown>>('content');

  private readonly health = httpResource<ActuatorHealth>(
    () => `${environment.backendRestUrl}/actuator/health`,
  );
  readonly isBackendDown = computed(() => {
    if (this.health.error()) return true;
    if (!this.health.hasValue()) return false;
    return this.health.value().status !== 'UP';
  });

  constructor() {
    const id = setInterval(() => this.health.reload(), HEALTH_POLL_INTERVAL_MS);
    inject(DestroyRef).onDestroy(() => clearInterval(id));
  }
}
