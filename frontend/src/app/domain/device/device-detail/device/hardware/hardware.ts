import {
  Component,
  computed,
  DestroyRef,
  inject,
  input,
  linkedSignal,
  OnInit,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ClrCommonFormsModule, ClrIcon, ClrSelectModule } from '@clr/angular';
import {
  DeviceBaseDetailsResponse,
  DeviceHardwareControllerService,
  NamedIdResponse,
  UpdateHardwareConfigRequest,
} from '@api/device';
import { OrElsePipe } from '../../../../../pipes/or-else-pipe';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import {
  ModelAppleSiliconControllerService,
  ModelColorControllerService,
  ModelStorageControllerService,
  ModelUnifiedMemoryControllerService,
} from '@api/model';
import { StompService } from '../../../../../websocket/stomp-service';

@Component({
  imports: [ClrIcon, ClrCommonFormsModule, ClrSelectModule, OrElsePipe, ReactiveFormsModule],
  selector: 'app-hardware',
  styleUrl: './hardware.css',
  templateUrl: './hardware.html',
})
export class Hardware implements OnInit {
  readonly deviceId = input.required<number>();
  readonly device = input.required<DeviceBaseDetailsResponse | undefined>();
  readonly appleSilicon = linkedSignal<NamedIdResponse | undefined>(
    () => this.device()?.appleSilicon,
  );
  readonly unifiedMemory = linkedSignal<NamedIdResponse | undefined>(
    () => this.device()?.unifiedMemory,
  );
  readonly storage = linkedSignal<NamedIdResponse | undefined>(() => this.device()?.storage);
  readonly color = linkedSignal<NamedIdResponse | undefined>(() => this.device()?.color);
  modelMemories = signal<NamedIdResponse[]>([]);
  modelStorages = signal<NamedIdResponse[]>([]);
  hardwareConfigEditModeActive = signal<boolean>(false);
  hardwareConfigForm = new FormGroup({
    newAppleSiliconId: new FormControl<number | null>(null),
    newMemoryId: new FormControl<number | null>(null),
    newStorageId: new FormControl<number | null>(null),
    newColorId: new FormControl<number | null>(null),
  });
  private readonly hardwareConfigModelId = computed(() =>
    this.hardwareConfigEditModeActive() ? this.device()?.model.id : undefined,
  );

  private hardwareApi = inject(DeviceHardwareControllerService);
  private appleSiliconApi = inject(ModelAppleSiliconControllerService);
  private colorApi = inject(ModelColorControllerService);
  private memoryApi = inject(ModelUnifiedMemoryControllerService);
  private storageApi = inject(ModelStorageControllerService);

  private readonly modelAppleSiliconsResource =
    this.appleSiliconApi.getAllAppleSiliconsForModelResource(() => {
      const modelId = this.hardwareConfigModelId();
      return modelId === undefined ? undefined : { modelId };
    });
  readonly modelAppleSilicons = computed(() =>
    this.modelAppleSiliconsResource.hasValue() ? this.modelAppleSiliconsResource.value() : [],
  );

  private readonly modelColorsResource = this.colorApi.getColorsForModelResource(() => {
    const modelId = this.hardwareConfigModelId();
    return modelId === undefined ? undefined : { modelId };
  });
  readonly modelColors = computed(() =>
    this.modelColorsResource.hasValue() ? this.modelColorsResource.value() : [],
  );

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<NamedIdResponse | null>(`/topic/devices/${this.deviceId()}/apple-silicon`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((appleSilicon) => {
        this.appleSilicon.set(appleSilicon ?? undefined);
      });

    this.webSocket
      .stream<NamedIdResponse | null>(`/topic/devices/${this.deviceId()}/unified-memory`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((unifiedMemory) => {
        this.unifiedMemory.set(unifiedMemory ?? undefined);
      });

    this.webSocket
      .stream<NamedIdResponse | null>(`/topic/devices/${this.deviceId()}/storage`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((storage) => {
        this.storage.set(storage ?? undefined);
      });

    this.webSocket
      .stream<NamedIdResponse | null>(`/topic/devices/${this.deviceId()}/color`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((color) => {
        this.color.set(color ?? undefined);
      });
  }

  activateHardwareConfigEditMode() {
    this.hardwareConfigEditModeActive.set(true);
    this.modelMemories.set(
      [this.unifiedMemory()].filter((memory): memory is NamedIdResponse => !!memory),
    );
    this.modelStorages.set(
      [this.storage()].filter((storage): storage is NamedIdResponse => !!storage),
    );

    this.hardwareConfigForm.patchValue({
      newAppleSiliconId: this.appleSilicon()?.id,
      newMemoryId: this.unifiedMemory()?.id,
      newStorageId: this.storage()?.id,
      newColorId: this.color()?.id,
    });

    if (this.appleSilicon()) {
      this.loadMemoryOptionsForAppleSilicon(this.appleSilicon()?.id as number);
      this.loadStorageOptions();
    }
  }

  loadMemoryOptions($event: Event) {
    const selectedAppleSiliconId = Number(($event.target as HTMLSelectElement).value);
    this.loadMemoryOptionsForAppleSilicon(selectedAppleSiliconId);
  }

  loadStorageOptions() {
    const selectedAppleSiliconId: number =
      this.hardwareConfigForm.controls.newAppleSiliconId.value!;

    this.storageApi
      .getStoragesForModelAndAppleSilicon(this.device()!.model.id, selectedAppleSiliconId)
      .subscribe((data) => {
        this.modelStorages.set(data);
      });
  }

  changeHardwareConfig() {
    const updateHardwareConfig: UpdateHardwareConfigRequest = {
      modelAppleSiliconId: this.hardwareConfigForm.controls.newAppleSiliconId.value!,
      modelAppleSiliconUnifiedMemoryId: this.hardwareConfigForm.controls.newMemoryId.value!,
      modelStorageId: this.hardwareConfigForm.controls.newStorageId.value!,
      modelColorId: this.hardwareConfigForm.controls.newColorId.value!,
    };
    this.hardwareApi.updateHardwareConfig(this.deviceId(), updateHardwareConfig).subscribe(() => {
      this.hardwareConfigEditModeActive.set(false);
    });
  }

  private loadMemoryOptionsForAppleSilicon(appleSiliconId: number) {
    this.memoryApi
      .getUnifiedMemoriesForModelAndAppleSilicon(this.device()!.model.id, appleSiliconId)
      .subscribe((data) => {
        this.modelMemories.set(data);
        this.loadStorageOptions();
      });
  }
}
