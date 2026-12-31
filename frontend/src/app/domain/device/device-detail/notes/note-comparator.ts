import { DeviceNoteResponse } from '@api/device';

export class NoteComparator {
  static compare(first: DeviceNoteResponse, second: DeviceNoteResponse): number {
    return Date.parse(second.date) - Date.parse(first.date) || second.noteId - first.noteId;
  }
}
