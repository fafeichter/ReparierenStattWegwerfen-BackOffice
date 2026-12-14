import { Component, DestroyRef, effect, inject, input, OnInit, signal } from '@angular/core';
import { OrElsePipe } from '../../../../../pipes/or-else-pipe';
import { DeviceSellingInvoiceControllerService } from '@api/device';
import { StompService } from '../../../../../websocket/stomp-service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

@Component({
  imports: [OrElsePipe],
  selector: 'app-invoice',
  styleUrl: './invoice.css',
  templateUrl: './invoice.html',
})
export class Invoice implements OnInit {
  deviceId = input.required<number>();
  readonly invoiceNumber = signal<number | undefined>(undefined);
  private readonly invoiceNumberResource = inject(
    DeviceSellingInvoiceControllerService,
  ).getDeviceSellingInvoiceNumberResource(() => ({ deviceId: this.deviceId() }));
  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  constructor() {
    effect(() => {
      if (this.invoiceNumberResource.hasValue()) {
        this.invoiceNumber.set(this.invoiceNumberResource.value());
      }
    });
  }

  ngOnInit(): void {
    this.webSocket
      .stream<number>(`/topic/devices/${this.deviceId()}/selling/invoice/number`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((invoiceNumber) => {
        this.invoiceNumberResource.update(() => invoiceNumber);
      });
  }
}
