import { Component, DestroyRef, inject, input, linkedSignal, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  DeviceSellingAccessoriesControllerService,
  DeviceSellingAccessoriesResponse,
} from '@api/device';
import { ClrIcon } from '@clr/angular';
import { SellingAccessoriesModal } from './selling-accessories-modal/selling-accessories-modal';
import { StompService } from '../../../../../websocket/stomp-service';

@Component({
  imports: [SellingAccessoriesModal, ClrIcon, SellingAccessoriesModal],
  selector: 'app-accessories',
  styleUrl: './accessories.css',
  templateUrl: './accessories.html',
})
export class Accessories implements OnInit {
  deviceId = input.required<number>();
  modalOpen = signal<boolean>(false);

  private deviceAccessoriesApi = inject(DeviceSellingAccessoriesControllerService);
  private readonly deviceAccessoriesResource =
    this.deviceAccessoriesApi.getSellingAccessoriesResource(() => ({ deviceId: this.deviceId() }));
  readonly deviceAccessories = linkedSignal<DeviceSellingAccessoriesResponse | undefined>(() =>
    this.deviceAccessoriesResource.hasValue() ? this.deviceAccessoriesResource.value() : undefined,
  );

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<DeviceSellingAccessoriesResponse>(
        `/topic/devices/${this.deviceId()}/selling/accessories`,
      )
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((deviceAccessories) => {
        this.deviceAccessories.set(deviceAccessories);
      });
  }
}
