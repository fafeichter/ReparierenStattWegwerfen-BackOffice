import { TestBed } from '@angular/core/testing';
import { DeviceNotesControllerService } from '@api/device';
import { of } from 'rxjs';
import { NAV_ITEM, textOf } from '../../../../../testing/card';
import { FakeStompService } from '../../../../../testing/fake-stomp-service';
import { writableResource } from '../../../../../testing/writable-resource';
import { StompService } from '../../../../websocket/stomp-service';
import { Notes } from './notes';

describe('Notes', () => {
  const deleteDeviceNote = vi.fn();
  const resource = writableResource<Record<string, unknown>[]>(undefined);
  let stomp: FakeStompService;

  function create() {
    resource.value.set([
      { noteId: 1, text: 'First note', date: '2026-12-03T10:00:00' },
      { noteId: 2, text: 'See https://example.org/page', date: '2026-12-01T10:00:00' },
    ]);
    stomp = new FakeStompService();
    deleteDeviceNote.mockReset().mockReturnValue(of(undefined));
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        {
          provide: DeviceNotesControllerService,
          useValue: { getDeviceNotesResource: vi.fn(() => resource), deleteDeviceNote },
        },
      ],
    });
    const fixture = TestBed.createComponent(Notes);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    return fixture;
  }

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('renders the notes and turns links into anchors', () => {
    const fixture = create();

    expect(textOf(fixture)).toContain('First note');
    const anchor = fixture.nativeElement.querySelector('a[target="_blank"]') as HTMLAnchorElement;
    expect(anchor.href).toBe('https://example.org/page');
  });

  it('keeps text without links and tolerates missing text', () => {
    const component = create().componentInstance;

    expect(component.linkify('plain')).toBe('plain');
    expect(component.linkify(undefined as unknown as string)).toBe('');
  });

  it('opens the edit modal for the chosen note', () => {
    const component = create().componentInstance;

    component.activateEditMode(2);

    expect(component.editNoteModalOpen()).toBe(true);
    expect(component.noteInEditMode()).toEqual({
      noteId: 2,
      text: 'See https://example.org/page',
      date: '2026-12-01T10:00:00',
    });
  });

  it('adds a note pushed over the websocket in the right order', () => {
    const fixture = create();

    stomp.emit('/topic/devices/7/notes', {
      noteId: 3,
      text: 'Pushed note',
      date: '2026-12-02T10:00:00',
    });
    fixture.detectChanges();

    expect(fixture.componentInstance.deviceNotes().map((note) => note.noteId)).toEqual([1, 3, 2]);
    expect(textOf(fixture)).toContain('Pushed note');
  });

  it('replaces an edited note pushed over the websocket', () => {
    const component = create().componentInstance;

    stomp.emit('/topic/devices/7/notes', {
      noteId: 2,
      text: 'Edited note',
      date: '2026-12-01T10:00:00',
    });

    expect(component.deviceNotes().map((note) => note.text)).toEqual(['First note', 'Edited note']);
  });

  it('removes a deleted note announced over the websocket', () => {
    const component = create().componentInstance;

    stomp.emit('/topic/devices/7/notes!', 1);

    expect(component.deviceNotes().map((note) => note.noteId)).toEqual([2]);
  });

  it('deletes a confirmed note and leaves the list to the websocket', () => {
    vi.stubGlobal(
      'confirm',
      vi.fn(() => true),
    );
    const component = create().componentInstance;

    component.deleteNote(1);

    expect(deleteDeviceNote).toHaveBeenCalledWith(7, 1);
    expect(component.deviceNotes()).toHaveLength(2);
  });

  it('keeps the note when the deletion is not confirmed', () => {
    vi.stubGlobal(
      'confirm',
      vi.fn(() => false),
    );
    const component = create().componentInstance;

    component.deleteNote(1);

    expect(deleteDeviceNote).not.toHaveBeenCalled();
    expect(component.deviceNotes()).toHaveLength(2);
  });
});
