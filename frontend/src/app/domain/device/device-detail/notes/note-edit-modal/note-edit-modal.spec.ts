import { TestBed } from '@angular/core/testing';
import { DeviceNotesControllerService } from '@api/device';
import { of } from 'rxjs';
import { NoteEditModal } from './note-edit-modal';

describe('NoteEditModal', () => {
  const editDeviceNote = vi.fn();

  function create() {
    editDeviceNote.mockReset().mockReturnValue(of(undefined));
    TestBed.configureTestingModule({
      providers: [{ provide: DeviceNotesControllerService, useValue: { editDeviceNote } }],
    });
    const fixture = TestBed.createComponent(NoteEditModal);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.componentRef.setInput('note', { noteId: 3, text: 'Old text' });
    fixture.componentRef.setInput('modalOpen', true);
    fixture.detectChanges();

    return fixture;
  }

  it('starts with the text of the note', () => {
    const component = create().componentInstance;

    expect(component.form.controls.text.value).toBe('Old text');
  });

  it('follows another note', () => {
    const fixture = create();

    fixture.componentRef.setInput('note', { noteId: 4, text: 'Other text' });
    fixture.detectChanges();

    expect(fixture.componentInstance.form.controls.text.value).toBe('Other text');
  });

  it('keeps the typed text when the note is changed by someone else', () => {
    const fixture = create();
    fixture.componentInstance.form.controls.text.setValue('Typed text');

    fixture.componentRef.setInput('note', { noteId: 3, text: 'Text of someone else' });
    fixture.detectChanges();

    expect(fixture.componentInstance.form.controls.text.value).toBe('Typed text');
  });

  it('does not accept an empty text', () => {
    const component = create().componentInstance;

    component.form.controls.text.setValue('');

    expect(component.form.valid).toBe(false);
  });

  it('saves the trimmed text and closes the modal', () => {
    const component = create().componentInstance;
    component.form.controls.text.setValue('  Better text ');

    component.editNote();

    expect(editDeviceNote).toHaveBeenCalledWith(7, 3, { text: 'Better text' });
    expect(component.modalOpen()).toBe(false);
    expect(component.isSubmitting()).toBe(false);
  });
});
