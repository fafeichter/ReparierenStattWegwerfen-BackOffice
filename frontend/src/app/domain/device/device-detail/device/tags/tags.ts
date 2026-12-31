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
import {
  DeviceBaseDetailsResponse,
  DeviceTagsControllerService,
  NamedIdResponse,
} from '@api/device';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ClrFormsModule, ClrIcon, ClrLabel } from '@clr/angular';
import { StompService } from '../../../../../websocket/stomp-service';

@Component({
  imports: [ClrLabel, ClrIcon, ReactiveFormsModule, ClrFormsModule],
  selector: 'app-tags',
  styleUrl: './tags.css',
  templateUrl: './tags.html',
})
export class Tags implements OnInit {
  readonly deviceId = input.required<number>();
  readonly device = input.required<DeviceBaseDetailsResponse | undefined>();
  readonly deviceTags = linkedSignal<NamedIdResponse[]>(() => this.device()?.tags ?? []);
  tagEditModeActive = signal<boolean>(false);
  tagForm = new FormGroup({
    newTagId: new FormControl<number | null>(null, [Validators.required]),
  });
  private tagsApi = inject(DeviceTagsControllerService);
  private readonly remainingDeviceTagsResource = this.tagsApi.getRemainingTagsResource(() =>
    this.tagEditModeActive() ? { deviceId: this.deviceId() } : undefined,
  );
  readonly remainingDeviceTags = computed(() =>
    this.remainingDeviceTagsResource.hasValue() ? this.remainingDeviceTagsResource.value() : [],
  );

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<NamedIdResponse>(`/topic/devices/${this.deviceId()}/tags`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((addedTag) => {
        this.deviceTags.update((currentTags) => [
          ...currentTags.filter((tag) => tag.id !== addedTag.id),
          addedTag,
        ]);
      });

    this.webSocket
      .stream<number>(`/topic/devices/${this.deviceId()}/tags!`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((removedTagId) => {
        this.deviceTags.update((currentTags) =>
          currentTags.filter((tag) => tag.id !== removedTagId),
        );
      });
  }

  activateTagEditMode() {
    this.tagEditModeActive.set(true);
    this.tagForm.patchValue({
      newTagId: null,
    });
  }

  addTag() {
    const selectedTagId = this.tagForm.controls.newTagId.value!;
    this.tagsApi.addTag(this.deviceId(), { tagId: selectedTagId }).subscribe(() => {
      this.tagEditModeActive.set(false);
    });
  }

  removeTag(tagId: number) {
    if (confirm('Do you really want to remove this tag?')) {
      this.tagsApi.removeTag(this.deviceId(), tagId).subscribe();
    }
  }
}
