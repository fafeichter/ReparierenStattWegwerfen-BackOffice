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
import {
  BusinessPartnerActivityControllerService,
  BusinessPartnerActivityResponse,
} from '@api/businesspartner';
import { DatePipe } from '@angular/common';
import { ClrCardModule, ClrIcon } from '@clr/angular';
import { NavItem } from '../../../../clarity-addons/scrollspy/scrollspy';
import { StompService } from '../../../../websocket/stomp-service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

@Component({
  imports: [DatePipe, ClrCardModule, ClrIcon],
  selector: 'app-activity',
  styleUrl: './activity.css',
  templateUrl: './activity.html',
})
export class Activity implements OnInit {
  businessPartnerId = input.required<number>();
  navItem = input.required<NavItem>();

  protected readonly visibleRowCount = 10;

  protected readonly expanded = signal(false);
  private readonly businessPartnerActivities = signal<BusinessPartnerActivityResponse[]>([]);
  protected readonly hiddenRowCount = computed(() =>
    Math.max(0, this.businessPartnerActivities().length - this.visibleRowCount),
  );
  // only the first rows are rendered until the user expands the list
  protected readonly visibleBusinessPartnerActivities = computed(() =>
    this.expanded()
      ? this.businessPartnerActivities()
      : this.businessPartnerActivities().slice(0, this.visibleRowCount),
  );
  private readonly activitiesResource = inject(
    BusinessPartnerActivityControllerService,
  ).getActivitiesResource(() => ({ businessPartnerId: this.businessPartnerId() }));

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  constructor() {
    effect(() => {
      if (this.activitiesResource.hasValue()) {
        this.businessPartnerActivities.set(this.activitiesResource.value());
      }
    });
  }

  ngOnInit(): void {
    this.webSocket
      .stream<BusinessPartnerActivityResponse>(
        `/topic/businesspartner/${this.businessPartnerId()}/activities`,
      )
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((activity) => {
        this.businessPartnerActivities.update((activities) => [activity, ...activities]);
      });
  }
}
