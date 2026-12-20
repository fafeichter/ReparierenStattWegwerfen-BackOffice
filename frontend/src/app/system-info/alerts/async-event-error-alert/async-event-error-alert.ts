import {
  Component,
  DestroyRef,
  inject,
  linkedSignal,
  OnInit,
  TemplateRef,
  viewChild,
} from '@angular/core';
import { DatePipe } from '@angular/common';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FailedAsyncEventControllerService, FailedAsyncEventResponse } from '@api/system';
import { StompService } from '../../../websocket/stomp-service';
import { FailedAsyncEventComparator } from './failed-async-event-comparator';

@Component({
  imports: [DatePipe],
  selector: 'app-async-event-error-alert',
  styleUrl: './async-event-error-alert.css',
  templateUrl: './async-event-error-alert.html',
})
export class AsyncEventErrorAlert implements OnInit {
  readonly content = viewChild.required<TemplateRef<unknown>>('content');

  private readonly failedAsyncEventsResource = inject(
    FailedAsyncEventControllerService,
  ).getFailedAsyncEventsResource();
  readonly failedAsyncEvents = linkedSignal<FailedAsyncEventResponse[]>(() =>
    this.failedAsyncEventsResource.hasValue() ? this.failedAsyncEventsResource.value() : [],
  );

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<FailedAsyncEventResponse>('/topic/system/events/failed')
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((newFailedAsyncEvent) => {
        this.failedAsyncEvents.update((currentFailedAsyncEvents) =>
          [...currentFailedAsyncEvents, newFailedAsyncEvent].sort(
            FailedAsyncEventComparator.compare,
          ),
        );
      });
  }
}
