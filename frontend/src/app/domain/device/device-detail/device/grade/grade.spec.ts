import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DeviceBaseDetailsResponse, DeviceGradeControllerService } from '@api/device';
import { of } from 'rxjs';
import { Grade } from './grade';

const DEVICE = {
  deviceId: 7,
  status: { id: 3, name: 'In repair' },
  model: { id: 2, name: 'MacBook Pro' },
  modelNumber: 'A2918',
  grade: { id: 1, name: 'A' },
  technicalSpecsUrl: 'https://support.apple.com',
  appleSilicon: { id: 11, name: 'M3' },
  unifiedMemory: { id: 12, name: '16 GB' },
  storage: { id: 13, name: '512 GB' },
  color: { id: 14, name: 'Silver' },
  serialNumber: 'C02ABCDE1234',
  batteryMaximumCapacity: 88,
  batteryCycleCount: 150,
  batteryStatus: { id: 2, name: 'Not replaced' },
} as DeviceBaseDetailsResponse;

describe('Grade', () => {
  const getAllGrades = vi.fn();
  const updateGrade = vi.fn();
  let fixture: ComponentFixture<Grade>;
  let component: Grade;
  let changed: number;

  beforeEach(() => {
    getAllGrades.mockReset().mockReturnValue(of([{ id: 1, tier: 'A' }]));
    updateGrade.mockReset().mockReturnValue(of(undefined));
    TestBed.configureTestingModule({
      providers: [
        { provide: DeviceGradeControllerService, useValue: { getAllGrades, updateGrade } },
      ],
    });

    fixture = TestBed.createComponent(Grade);
    fixture.componentRef.setInput('device', DEVICE);
    component = fixture.componentInstance;
    changed = 0;
    component.changed.subscribe(() => changed++);
    fixture.detectChanges();
  });

  it('loads the grades when editing starts', () => {
    component.activateGradeEditMode();

    expect(component.gradeEditModeActive()).toBe(true);
    expect(component.gradeForm.value).toEqual({ newGradeId: 1 });
    expect(component.deviceGrades()).toEqual([{ id: 1, tier: 'A' }]);
  });

  it('requires a grade', () => {
    component.gradeForm.controls.newGradeId.setValue(null);

    expect(component.gradeForm.valid).toBe(false);
  });

  it('saves the selected grade and reports the change', () => {
    component.activateGradeEditMode();
    component.gradeForm.setValue({ newGradeId: '2' as unknown as number });

    component.changeGrade();

    expect(updateGrade).toHaveBeenCalledWith(7, { gradeId: 2 });
    expect(component.gradeEditModeActive()).toBe(false);
    expect(changed).toBe(1);
  });
});
