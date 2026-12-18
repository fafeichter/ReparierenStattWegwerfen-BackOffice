import { Component, computed, inject, input, output, signal } from '@angular/core';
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

@Component({
  imports: [ClrIcon, ClrCommonFormsModule, ClrSelectModule, OrElsePipe, ReactiveFormsModule],
  selector: 'app-hardware',
  styleUrl: './hardware.css',
  templateUrl: './hardware.html',
})
export class Hardware {
  readonly device = input.required<DeviceBaseDetailsResponse | undefined>();
  readonly deviceId = computed(() => this.device()?.deviceId as number);
  readonly changed = output();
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

  activateHardwareConfigEditMode() {
    this.hardwareConfigEditModeActive.set(true);
    this.modelMemories.set(
      [this.device()?.unifiedMemory].filter((memory): memory is NamedIdResponse => !!memory),
    );
    this.modelStorages.set(
      [this.device()?.storage].filter((storage): storage is NamedIdResponse => !!storage),
    );

    this.hardwareConfigForm.patchValue({
      newAppleSiliconId: this.device()!.appleSilicon?.id,
      newMemoryId: this.device()!.unifiedMemory?.id,
      newStorageId: this.device()!.storage?.id,
      newColorId: this.device()!.color?.id,
    });

    if (this.device()!.appleSilicon) {
      this.loadMemoryOptionsForAppleSilicon(this.device()!.appleSilicon?.id as number);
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
      this.changed.emit();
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
