import { TestBed } from '@angular/core/testing';
import { DeviceNotesControllerService } from '@api/device';
import { of } from 'rxjs';
import { NoteAddModal } from './note-add-modal';

describe('NoteAddModal', () => {
  const addDeviceNote = vi.fn();

  function create() {
    addDeviceNote.mockReset().mockReturnValue(of(undefined));
    TestBed.configureTestingModule({
      providers: [{ provide: DeviceNotesControllerService, useValue: { addDeviceNote } }],
    });
    const fixture = TestBed.createComponent(NoteAddModal);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.componentRef.setInput('modalOpen', false);
    fixture.detectChanges();

    return fixture;
  }

  it('requires a text', () => {
    const component = create().componentInstance;

    expect(component.form.valid).toBe(false);
    component.form.controls.text.setValue('Note');
    expect(component.form.valid).toBe(true);
  });

  it('resets the form whenever the modal opens', () => {
    const fixture = create();
    fixture.componentInstance.form.controls.text.setValue('Old text');

    fixture.componentRef.setInput('modalOpen', true);
    fixture.detectChanges();

    expect(fixture.componentInstance.form.controls.text.value).toBeNull();
  });

  it('saves the trimmed note, closes the modal and reports the save', () => {
    const fixture = create();
    const component = fixture.componentInstance;
    let saved = 0;
    component.saved.subscribe(() => saved++);
    fixture.componentRef.setInput('modalOpen', true);
    fixture.detectChanges();
    component.form.controls.text.setValue('  New note  ');

    component.addNote();

    expect(addDeviceNote).toHaveBeenCalledWith(7, { text: 'New note' });
    expect(component.modalOpen()).toBe(false);
    expect(component.isSubmitting()).toBe(false);
    expect(saved).toBe(1);
  });
});
