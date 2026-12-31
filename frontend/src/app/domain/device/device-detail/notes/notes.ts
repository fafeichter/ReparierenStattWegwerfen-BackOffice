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
  ClrCardModule,
  ClrCommonFormsModule,
  ClrIcon,
  ClrModalModule,
  ClrTextareaModule,
} from '@clr/angular';
import { DatePipe } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { DeviceNoteResponse, DeviceNotesControllerService } from '@api/device';
import { NavItem } from '../../../../clarity-addons/scrollspy/scrollspy';
import { NoteEditModal } from './note-edit-modal/note-edit-modal';
import { NoteAddModal } from './note-add-modal/note-add-modal';
import { StompService } from '../../../../websocket/stomp-service';
import { NoteComparator } from './note-comparator';

@Component({
  selector: 'app-notes',
  imports: [
    ClrCommonFormsModule,
    ClrIcon,
    ClrModalModule,
    ClrTextareaModule,
    DatePipe,
    FormsModule,
    ReactiveFormsModule,
    ClrCardModule,
    NoteEditModal,
    NoteAddModal,
  ],
  templateUrl: './notes.html',
  styleUrl: './notes.css',
})
export class Notes implements OnInit {
  deviceId = input.required<number>();
  navItem = input.required<NavItem>();
  addNoteModalOpen = signal<boolean>(false);

  editNoteModalOpen = signal<boolean>(false);
  noteIdInEditMode = signal<number | undefined>(undefined);
  noteInEditMode = computed(() =>
    this.deviceNotes().find((note) => note.noteId === this.noteIdInEditMode()),
  );
  private notesApi = inject(DeviceNotesControllerService);
  private readonly deviceNotesResource = this.notesApi.getDeviceNotesResource(() => ({
    deviceId: this.deviceId(),
  }));
  readonly deviceNotes = linkedSignal<DeviceNoteResponse[]>(() =>
    this.deviceNotesResource.hasValue() ? this.deviceNotesResource.value() : [],
  );

  private readonly webSocket = inject(StompService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.webSocket
      .stream<DeviceNoteResponse>(`/topic/devices/${this.deviceId()}/notes`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((changedNote) => {
        this.deviceNotes.update((currentNotes) =>
          [...currentNotes.filter((note) => note.noteId !== changedNote.noteId), changedNote].sort(
            NoteComparator.compare,
          ),
        );
      });

    this.webSocket
      .stream<number>(`/topic/devices/${this.deviceId()}/notes!`)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((deletedNoteId) => {
        this.deviceNotes.update((currentNotes) =>
          currentNotes.filter((note) => note.noteId !== deletedNoteId),
        );
      });
  }

  deleteNote(oldDeviceNoteId: number) {
    if (confirm('Do you really want to delete this note?')) {
      this.notesApi.deleteDeviceNote(this.deviceId(), oldDeviceNoteId).subscribe();
    }
  }

  activateEditMode(noteId: number) {
    this.noteIdInEditMode.set(noteId);
    this.editNoteModalOpen.set(true);
  }

  linkify(text: string): string {
    return (text ?? '').replace(
      /(https?:\/\/\S+)/g,
      (url) => `<a href="${url}" target="_blank" rel="noopener">${url}</a>`,
    );
  }
}
