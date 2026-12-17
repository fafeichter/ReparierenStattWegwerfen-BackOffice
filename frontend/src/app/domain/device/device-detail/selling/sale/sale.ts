import { Component, DestroyRef, effect, inject, input, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ClrIcon } from '@clr/angular';
import {
  DeviceBusinessPartnerControllerService,
  DeviceSellingControllerService,
  DeviceSellingDetailsResponse,
} from '@api/device';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { OrElsePipe } from '../../../../../pipes/or-else-pipe';
import { StompService } from '../../../../../websocket/stomp-service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

@Component({
  imports: [RouterLink, ClrIcon, CurrencyPipe, DatePipe, OrElsePipe],
  selector: 'app-sale',
  styleUrl: './sale.css',
  templateUrl: './sale.html',
})
export class Sale implements OnInit {
  deviceId = input.required<number>();
  readonly deviceSelling = signal<DeviceSellingDetailsResponse | undefined>(undefined);
  private deviceBusinessPartnerApi = inject(DeviceBusinessPartnerControllerService);
  private readonly deviceSellingResource = inject(
    DeviceSellingControllerService,
  ).getDeviceSellingDetailsResource(() => ({ deviceId: this.deviceId() }));
  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  constructor() {
    effect(() => {
      if (this.deviceSellingResource.hasValue()) {
        this.deviceSelling.set(this.deviceSellingResource.value());
      }
    });
  }

  ngOnInit(): void {
    this.webSocket
      .stream<DeviceSellingDetailsResponse>(`/topic/devices/${this.deviceId()}/selling`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((deviceSelling) => {
        this.deviceSellingResource.update(() => deviceSelling);
      });
  }

  protected setBuyerToAsgoodasnew() {
    this.deviceBusinessPartnerApi
      .setBuyerToAsGoodAsNew(this.deviceId())
      .subscribe((deviceBuyer) => {
        this.deviceSellingResource.value.update((deviceSelling) => {
          return {
            ...deviceSelling!,
            buyer: deviceBuyer,
          };
        });
      });
  }

  protected unsetBuyer() {
    this.deviceBusinessPartnerApi.unsetBuyer(this.deviceId()).subscribe(() => {
      this.deviceSellingResource.value.update((deviceSelling) => {
        return {
          ...deviceSelling!,
          buyer: undefined,
        };
      });
    });
  }
}
