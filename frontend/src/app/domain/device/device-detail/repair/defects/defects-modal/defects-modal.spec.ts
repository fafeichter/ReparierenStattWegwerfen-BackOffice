import { TestBed } from '@angular/core/testing';
import { DeviceDefectsControllerService } from '@api/device';
import { of } from 'rxjs';
import { writableResource } from '../../../../../../../testing/writable-resource';
import { DefectsModal } from './defects-modal';

describe('DefectsModal', () => {
  const updateDefects = vi.fn();
  const getDeviceDefectDetailsResource = vi.fn();
  const resource = writableResource<Record<string, unknown>>({
    reportedDefect: 'Broken display',
    correctedDefect: 'Display is fine',
  });

  function create() {
    resource.value.set({ reportedDefect: 'Broken display', correctedDefect: 'Display is fine' });
    updateDefects.mockReset().mockReturnValue(of(undefined));
    getDeviceDefectDetailsResource.mockReset().mockReturnValue(resource);
    TestBed.configureTestingModule({
      providers: [
        {
          provide: DeviceDefectsControllerService,
          useValue: { getDeviceDefectDetailsResource, updateDefects },
        },
      ],
    });
    const fixture = TestBed.createComponent(DefectsModal);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.componentRef.setInput('modalOpen', false);
    fixture.detectChanges();

    return fixture;
  }

  it('loads the defects only while the modal is open', () => {
    const fixture = create();
    const params = getDeviceDefectDetailsResource.mock.calls[0][0] as () => unknown;
    expect(params()).toBeUndefined();

    fixture.componentRef.setInput('modalOpen', true);

    expect(params()).toEqual({ deviceId: 7 });
  });

  it('fills the form with the loaded defects', () => {
    const fixture = create();

    fixture.detectChanges();

    expect(fixture.componentInstance.defectsForm.value).toEqual({
      reportedDefect: 'Broken display',
      correctedDefect: 'Display is fine',
    });
  });

  it('saves the defects when there is no corrected defect', () => {
    const fixture = create();
    const component = fixture.componentInstance;
    fixture.componentRef.setInput('modalOpen', true);
    component.defectsForm.setValue({ reportedDefect: 'Scratch', correctedDefect: null });

    component.updateDefects();

    expect(updateDefects).toHaveBeenCalledWith(7, {
      reportedDefect: 'Scratch',
      correctedDefect: undefined,
    });
    expect(component.modalOpen()).toBe(false);
    expect(component.isSubmitting()).toBe(false);
  });

  it('requires a reported defect', () => {
    const fixture = create();
    fixture.componentInstance.defectsForm.controls.reportedDefect.setValue('');

    expect(fixture.componentInstance.defectsForm.valid).toBe(false);
  });

  it('saves the trimmed defects, closes the modal and reports the save', () => {
    const fixture = create();
    const component = fixture.componentInstance;
    let saved = 0;
    component.saved.subscribe(() => saved++);
    fixture.componentRef.setInput('modalOpen', true);
    component.defectsForm.setValue({ reportedDefect: '  Scratch ', correctedDefect: ' Polished ' });

    component.updateDefects();

    expect(updateDefects).toHaveBeenCalledWith(7, {
      reportedDefect: 'Scratch',
      correctedDefect: 'Polished',
    });
    expect(component.modalOpen()).toBe(false);
    expect(component.isSubmitting()).toBe(false);
    expect(resource.value()).toEqual({ reportedDefect: 'Scratch', correctedDefect: 'Polished' });
    expect(saved).toBe(1);
  });
});
