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
import { DeviceActivityControllerService, DeviceActivityDto } from '@api/device';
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
  readonly deviceActivities = signal<DeviceActivityDto[]>([]);
  protected readonly visibleRowCount = 10;
  protected readonly expanded = signal(false);
  protected readonly hiddenRowCount = computed(() =>
    Math.max(0, this.deviceActivities().length - this.visibleRowCount),
  );
  // only the first rows are rendered until the user expands the list
  protected readonly visibleDeviceActivities = computed(() =>
    this.expanded()
      ? this.deviceActivities()
      : this.deviceActivities().slice(0, this.visibleRowCount),
  );
  private readonly maxActivities = 100;
  private readonly activitiesResource = inject(
    DeviceActivityControllerService,
  ).getActivitiesForDeviceResource(() => ({ deviceId: this.deviceId() }));
  private readonly ws = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  constructor() {
    effect(() => {
      if (this.activitiesResource.hasValue()) {
        this.deviceActivities.set(this.activitiesResource.value());
      }
    });
  }

  ngOnInit(): void {
    this.ws
      .stream<DeviceActivityDto>(`/topic/device/${this.deviceId()}/activities`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((activity) => {
        this.deviceActivities.update((activities) =>
          [activity, ...activities].slice(0, this.maxActivities),
        );
      });
  }
}
