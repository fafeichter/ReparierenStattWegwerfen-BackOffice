import { Component, DestroyRef, effect, inject, input, OnInit, signal } from '@angular/core';
import { ClrIcon } from '@clr/angular';
import { CurrencyPipe } from '@angular/common';
import { DeviceEarningsControllerService } from '@api/device';
import { StompService } from '../../../../websocket/stomp-service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

@Component({
  imports: [ClrIcon, CurrencyPipe],
  selector: 'app-earnings',
  styleUrl: './earnings.css',
  templateUrl: './earnings.html',
})
export class Earnings implements OnInit {
  deviceId = input.required<number>();

  private readonly earningsResource = inject(
    DeviceEarningsControllerService,
  ).getDeviceEarningsResource(() => ({ deviceId: this.deviceId() }));

  private readonly earnings = signal<number>(0);

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  constructor() {
    effect(() => {
      if (this.earningsResource.hasValue()) {
        this.earnings.set(this.earningsResource.value());
      }
    });
  }

  ngOnInit(): void {
    this.webSocket
      .stream<number>(`/topic/devices/${this.deviceId()}/earnings`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((earnings) => {
        this.earningsResource.update(() => earnings);
      });
  }
}
