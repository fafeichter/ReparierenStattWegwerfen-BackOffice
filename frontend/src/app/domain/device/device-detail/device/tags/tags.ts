import { Component, computed, inject, input, output, signal } from '@angular/core';
import { DeviceBaseDetailsResponse, DeviceTagsControllerService } from '@api/device';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ClrFormsModule, ClrIcon, ClrLabel } from '@clr/angular';

@Component({
  imports: [ClrLabel, ClrIcon, ReactiveFormsModule, ClrFormsModule],
  selector: 'app-tags',
  styleUrl: './tags.css',
  templateUrl: './tags.html',
})
export class Tags {
  readonly device = input.required<DeviceBaseDetailsResponse | undefined>();
  readonly deviceId = computed(() => this.device()?.deviceId as number);
  readonly changed = output();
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
