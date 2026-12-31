import {
  Component,
  computed,
  DestroyRef,
  effect,
  inject,
  input,
  linkedSignal,
  OnInit,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  CreateDeviceSparePartRequest,
  DeviceSparePartResponse,
  DeviceSparePartsControllerService,
} from '@api/device';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ClrDatagridModule, ClrIcon, ClrNumberInputModule, ClrSelectModule } from '@clr/angular';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { StompService } from '../../../../../websocket/stomp-service';
import { SparePartComparator } from './spare-part-comparator';

@Component({
  imports: [
    ClrDatagridModule,
    ClrIcon,
    CurrencyPipe,
    DatePipe,
    ReactiveFormsModule,
    ClrSelectModule,
    ClrNumberInputModule,
  ],
  selector: 'app-spare-parts',
  styleUrl: './spare-parts.css',
  templateUrl: './spare-parts.html',
})
export class SpareParts implements OnInit {
  form = new FormGroup({
    sparePartId: new FormControl<number | null>(null, [Validators.required]),
    priceNetto: new FormControl<number | null>(null, [Validators.required, Validators.min(0.01)]),
  });

  deviceId = input.required<number>();

  modalOpen = signal<boolean>(false);
  isSubmitting = signal<boolean>(false);

  sparePartEditModeActive = signal<boolean>(false);
  private deviceSparePartsApi = inject(DeviceSparePartsControllerService);
  private readonly deviceSparePartsResource = this.deviceSparePartsApi.getDeviceSparePartsResource(
    () => ({ deviceId: this.deviceId() }),
  );
  readonly deviceSpareParts = linkedSignal<DeviceSparePartResponse[]>(() =>
    this.deviceSparePartsResource.hasValue() ? this.deviceSparePartsResource.value() : [],
  );
  readonly totalSparePartsCost = computed(() => {
    const totalCents = this.deviceSpareParts().reduce(
      (sum, part) => sum + Math.round(part.priceNetto * 100),
      0,
    );
    return totalCents / 100;
  });
  // only loaded (and re-loaded) while the spare part form is open
  private readonly availableSparePartsResource =
    this.deviceSparePartsApi.getAvailableSparePartsForDeviceResource(() =>
      this.sparePartEditModeActive() ? { deviceId: this.deviceId() } : undefined,
    );
  readonly availableSpareParts = computed(() =>
    this.availableSparePartsResource.hasValue() ? this.availableSparePartsResource.value() : [],
  );

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  constructor() {
    effect(() => {
      if (this.sparePartEditModeActive()) {
        this.form.reset();
      }
    });
  }

  ngOnInit(): void {
    this.webSocket
      .stream<DeviceSparePartResponse>(`/topic/devices/${this.deviceId()}/spare-parts`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((addedSparePart) => {
        this.deviceSpareParts.update((currentSpareParts) =>
          [
            ...currentSpareParts.filter(
              (sparePart) => sparePart.deviceSparePartId !== addedSparePart.deviceSparePartId,
            ),
            addedSparePart,
          ].sort(SparePartComparator.compare),
        );
      });

    this.webSocket
      .stream<number>(`/topic/devices/${this.deviceId()}/spare-parts!`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((deletedSparePartId) => {
        this.deviceSpareParts.update((currentSpareParts) =>
          currentSpareParts.filter(
            (sparePart) => sparePart.deviceSparePartId !== deletedSparePartId,
          ),
        );
      });
  }

  saveSparePart() {
    const newDeviceSparePart: CreateDeviceSparePartRequest = {
      sparePartId: this.form.controls.sparePartId.value!,
      priceNetto: this.form.controls.priceNetto.value!,
    };

    this.deviceSparePartsApi
      .addDeviceSparePart(this.deviceId(), newDeviceSparePart)
      .subscribe(() => {
        this.sparePartEditModeActive.set(false);
        this.form.reset();
      });
  }

  deleteDeviceSparePart(oldDeviceSparePartId: number) {
    this.sparePartEditModeActive.set(false);
    this.form.reset();

    if (confirm('Do you really want to remove this spare part?')) {
      this.deviceSparePartsApi
        .deleteDeviceSparePart(this.deviceId(), oldDeviceSparePartId)
        .subscribe(() => {
          this.form.reset();
        });
    }
  }
}
