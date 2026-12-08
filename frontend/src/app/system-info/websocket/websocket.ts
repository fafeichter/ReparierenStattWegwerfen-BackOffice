import { Component, computed, inject, input } from '@angular/core';
import { ClrCardModule, ClrIcon } from '@clr/angular';
import { NavItem } from '../../clarity-addons/scrollspy/scrollspy';
import { stompConfig } from '../../websocket/stomp.config';
import { ReconnectionTimeMode } from '@stomp/stompjs';
import { StompService } from '../../websocket/stomp-service';
import { SystemInfoControllerService } from '@api/application';
import { KeyValuePipe } from '@angular/common';

@Component({
  imports: [ClrCardModule, ClrIcon, KeyValuePipe],
  selector: 'app-websocket',
  styleUrl: './websocket.css',
  templateUrl: './websocket.html',
})
export class Websocket {
  navItem = input.required<NavItem>();
  protected readonly stompConfig = stompConfig;
  protected readonly ReconnectionTimeMode = ReconnectionTimeMode;
  private readonly systemInfoResource = inject(SystemInfoControllerService).getSystemInfoResource();
  readonly backendSystemInfo = computed(() =>
    this.systemInfoResource.hasValue() ? this.systemInfoResource.value() : undefined,
  );
  hasUserSessions = computed(
    () => Object.keys(this.backendSystemInfo()?.webSocket?.stomp?.userSessions ?? {}).length > 0,
  );
  hasSubscribedTopics = computed(
    () =>
      Object.keys(this.backendSystemInfo()?.webSocket?.stomp?.subscribedTopics ?? {}).length > 0,
  );
  private readonly webSocketService = inject(StompService);
}
