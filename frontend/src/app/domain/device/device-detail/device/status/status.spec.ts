import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DeviceBaseDetailsResponse, DeviceStatusControllerService } from '@api/device';
import { of } from 'rxjs';
import { Status } from './status';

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

describe('Status', () => {
  const getAllNonSystemStatus = vi.fn();
  const updateStatus = vi.fn();
  let fixture: ComponentFixture<Status>;
  let component: Status;
  let changed: number;

  beforeEach(() => {
    getAllNonSystemStatus.mockReset().mockReturnValue(of([{ id: 3, name: 'In repair' }]));
    updateStatus.mockReset().mockReturnValue(of(undefined));
    TestBed.configureTestingModule({
      providers: [
        {
          provide: DeviceStatusControllerService,
          useValue: { getAllNonSystemStatus, updateStatus },
        },
      ],
    });

    fixture = TestBed.createComponent(Status);
    fixture.componentRef.setInput('device', DEVICE);
    component = fixture.componentInstance;
    changed = 0;
    component.changed.subscribe(() => changed++);
    fixture.detectChanges();
  });

  it('loads the selectable states when editing starts', () => {
    component.activateStatusEditMode();

    expect(component.statusEditModeActive()).toBe(true);
    expect(component.statusForm.value).toEqual({ newStatusId: 3 });
    expect(component.deviceStatus()).toEqual([{ id: 3, name: 'In repair' }]);
  });

  it('requires a status', () => {
    component.statusForm.controls.newStatusId.setValue(null);

    expect(component.statusForm.valid).toBe(false);
  });

  it('saves the selected status and reports the change', () => {
    component.activateStatusEditMode();
    component.statusForm.setValue({ newStatusId: '4' as unknown as number });

    component.changeStatus();

    expect(updateStatus).toHaveBeenCalledWith(7, { statusId: 4 });
    expect(component.statusEditModeActive()).toBe(false);
    expect(changed).toBe(1);
  });

  it('switches to the selling mode for the status sold', () => {
    component.statusSelected({ target: { value: '6' } } as unknown as Event);
    expect(component.statusSellingModeActive()).toBe(true);

    component.statusSelected({ target: { value: '3' } } as unknown as Event);
    expect(component.statusSellingModeActive()).toBe(false);
  });
});
