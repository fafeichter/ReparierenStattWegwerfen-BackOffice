import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DeviceBaseDetailsResponse, DeviceGradeControllerService } from '@api/device';
import { of } from 'rxjs';
import { FakeStompService } from '../../../../../../testing/fake-stomp-service';
import { StompService } from '../../../../../websocket/stomp-service';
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
  let stomp: FakeStompService;

  beforeEach(() => {
    getAllGrades.mockReset().mockReturnValue(of([{ id: 1, tier: 'A' }]));
    updateGrade.mockReset().mockReturnValue(of(undefined));
    stomp = new FakeStompService();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        { provide: DeviceGradeControllerService, useValue: { getAllGrades, updateGrade } },
      ],
    });

    fixture = TestBed.createComponent(Grade);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.componentRef.setInput('device', DEVICE);
    component = fixture.componentInstance;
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

  it('saves the selected grade', () => {
    component.activateGradeEditMode();
    component.gradeForm.setValue({ newGradeId: '2' as unknown as number });

    component.changeGrade();

    expect(updateGrade).toHaveBeenCalledWith(7, { gradeId: 2 });
    expect(component.gradeEditModeActive()).toBe(false);
    expect(component.grade()).toEqual({ id: 1, name: 'A' });
  });

  it('shows the grade pushed over the websocket', () => {
    stomp.emit('/topic/devices/7/grade', { id: 2, name: 'B - Good' });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('B - Good');
  });
});
