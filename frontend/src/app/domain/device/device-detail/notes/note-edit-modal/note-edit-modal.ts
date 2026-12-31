import {
  Component,
  computed,
  effect,
  inject,
  input,
  model,
  signal,
  untracked,
} from '@angular/core';
import {
  ClrCommonFormsModule,
  ClrIcon,
  ClrLoadingButtonModule,
  ClrLoadingModule,
  ClrModalModule,
  ClrTextareaModule,
} from '@clr/angular';
import {
  FormControl,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { DeviceNoteResponse, DeviceNotesControllerService } from '@api/device';
import { Autofocus } from '../../../../../clarity-addons/input/autofocus';

@Component({
  imports: [
    ClrCommonFormsModule,
    ClrIcon,
    ClrModalModule,
    ClrTextareaModule,
    FormsModule,
    ReactiveFormsModule,
    Autofocus,
    ClrLoadingModule,
    ClrLoadingButtonModule,
  ],
  selector: 'app-note-edit-modal',
  styleUrl: './note-edit-modal.css',
  templateUrl: './note-edit-modal.html',
})
export class NoteEditModal {
  deviceId = input.required<number>();
  note = input.required<DeviceNoteResponse>();
  modalOpen = model.required<boolean>();
  isSubmitting = signal<boolean>(false);

  form = new FormGroup({
    text: new FormControl<string | null>(null, [Validators.required]),
  });

  private readonly noteId = computed(() => this.note().noteId);
  private notesApi = inject(DeviceNotesControllerService);

  constructor() {
    effect(() => {
      this.noteId();
      this.form.reset({ text: untracked(this.note).text });
    });
  }

  editNote() {
    this.isSubmitting.set(true);

    this.notesApi
      .editDeviceNote(this.deviceId(), this.noteId(), {
        text: this.form.controls.text.value!.trim(),
      })
      .subscribe(() => {
        this.isSubmitting.set(false);
        this.modalOpen.set(false);
      });
  }
}
