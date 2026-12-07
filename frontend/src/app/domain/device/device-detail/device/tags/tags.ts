import { Component, computed, inject, input, output, signal } from '@angular/core';
import { DeviceBaseDetailsDto, DeviceTagsControllerService, NamedIdDto } from '@api/device';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ClrFormsModule, ClrIcon, ClrLabel } from '@clr/angular';

@Component({
  imports: [ClrLabel, ClrIcon, ReactiveFormsModule, ClrFormsModule],
  selector: 'app-tags',
  styleUrl: './tags.css',
  templateUrl: './tags.html',
})
export class Tags {
  readonly device = input.required<DeviceBaseDetailsDto | undefined>();
  readonly deviceId = computed(() => this.device()?.deviceId!);
  readonly changed = output();
  tagEditModeActive = signal<boolean>(false);
  tagForm = new FormGroup({
    newTagId: new FormControl<number | null>(null, [Validators.required]),
  });
  private tagsApi = inject(DeviceTagsControllerService);
  private readonly availableDeviceTagsResource = this.tagsApi.getAvailableTagsResource(() =>
    this.tagEditModeActive() ? { deviceId: this.deviceId() } : undefined,
  );
  readonly availableDeviceTags = computed(() =>
    this.availableDeviceTagsResource.hasValue() ? this.availableDeviceTagsResource.value() : [],
  );

  activateTagEditMode() {
    this.tagEditModeActive.set(true);
    this.tagForm.patchValue({
      newTagId: null,
    });
  }

  addTag() {
    const selectedTagId = this.tagForm.controls.newTagId.value!;
    this.tagsApi.addTag(this.deviceId(), selectedTagId).subscribe(() => {
      // read the tag first: closing the edit mode unloads the available tags
      const addedTag: NamedIdDto = this.availableDeviceTags().find((deviceTag) => {
        return deviceTag.id == selectedTagId;
      })!;
      this.tagEditModeActive.set(false);

      this.changed.emit();
    });
  }

  removeTag(tagId: number) {
    if (confirm('Do you really want to remove this tag?')) {
      this.tagsApi.removeTag(this.deviceId(), tagId).subscribe(() => {
        this.changed.emit();
      });
    }
  }
}
