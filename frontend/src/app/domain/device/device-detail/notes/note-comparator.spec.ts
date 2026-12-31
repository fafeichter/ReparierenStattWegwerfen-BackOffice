import { DeviceNoteResponse } from '@api/device';
import { NoteComparator } from './note-comparator';

describe('NoteComparator', () => {
  function sortedIds(notes: DeviceNoteResponse[]): number[] {
    return notes.sort(NoteComparator.compare).map((note) => note.noteId);
  }

  it('orders by date descending', () => {
    expect(
      sortedIds([
        { noteId: 1, text: '', date: '2026-12-01T10:00:00' },
        { noteId: 2, text: '', date: '2026-12-03T10:00:00' },
        { noteId: 3, text: '', date: '2026-12-02T10:00:00' },
      ]),
    ).toEqual([2, 3, 1]);
  });

  it('orders by note id descending when the dates are equal', () => {
    expect(
      sortedIds([
        { noteId: 4, text: '', date: '2026-12-01T10:00:00' },
        { noteId: 9, text: '', date: '2026-12-01T10:00:00' },
      ]),
    ).toEqual([9, 4]);
  });
});
