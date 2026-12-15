import {
  Component,
  computed,
  DestroyRef,
  effect,
  inject,
  input,
  OnInit,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { DeviceActivityControllerService, DeviceActivityResponse } from '@api/device';
import { ClrCardModule, ClrIcon } from '@clr/angular';
import { NavItem } from '../../../../clarity-addons/scrollspy/scrollspy';
import { StompService } from '../../../../websocket/stomp-service';

@Component({
  selector: 'app-activity',
  imports: [DatePipe, ClrCardModule, ClrIcon],
  templateUrl: './activity.html',
})
export class Activity implements OnInit {
  deviceId = input.required<number>();
  navItem = input.required<NavItem>();

  protected readonly visibleRowCount = 10;

  protected readonly expanded = signal(false);
  private readonly deviceActivities = signal<DeviceActivityResponse[]>([]);
  protected readonly hiddenRowCount = computed(() =>
    Math.max(0, this.deviceActivities().length - this.visibleRowCount),
  );
  // only the first rows are rendered until the user expands the list
  protected readonly visibleDeviceActivities = computed(() =>
    this.expanded()
      ? this.deviceActivities()
      : this.deviceActivities().slice(0, this.visibleRowCount),
  );
  private readonly activitiesResource = inject(
    DeviceActivityControllerService,
  ).getActivitiesForDeviceResource(() => ({ deviceId: this.deviceId() }));

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  constructor() {
    effect(() => {
      if (this.activitiesResource.hasValue()) {
        this.addActivities(this.activitiesResource.value());
      }
    });
  }

  ngOnInit(): void {
    this.webSocket
      .stream<DeviceActivityResponse>(`/topic/devices/${this.deviceId()}/activities`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((activity) => this.addActivities([activity]));
  }

  private addActivities(incomingActivities: DeviceActivityResponse[]): void {
    this.deviceActivities.update((currentActivities) => {
      const activitiesById = new Map(
        currentActivities.map((activity) => [activity.deviceActivityId, activity]),
      );
      incomingActivities.forEach((activity) =>
        activitiesById.set(activity.deviceActivityId, activity),
      );

      return [...activitiesById.values()].sort(
        (first, second) =>
          Date.parse(second.date) - Date.parse(first.date) ||
          second.deviceActivityId - first.deviceActivityId,
      );
    });
  }
}
