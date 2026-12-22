import { ComponentFixture, TestBed } from '@angular/core/testing';
import {
  DeviceBaseDetailsResponse,
  DeviceBatteryHealthControllerService,
  DeviceBatteryStatusControllerService,
} from '@api/device';
import { of } from 'rxjs';
import { Battery } from './battery';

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

describe('Battery', () => {
  const updateBattery = vi.fn();
  const updateBatteryStatus = vi.fn();
  const getAllBatteryStatus = vi.fn();
  let fixture: ComponentFixture<Battery>;
  let component: Battery;
  let changed: number;

  beforeEach(() => {
    updateBattery.mockReset().mockReturnValue(of(undefined));
    updateBatteryStatus.mockReset().mockReturnValue(of(undefined));
    getAllBatteryStatus.mockReset().mockReturnValue(of([{ id: 1, name: 'Replaced' }]));
    TestBed.configureTestingModule({
      providers: [
        {
          provide: DeviceBatteryStatusControllerService,
          useValue: { getAllBatteryStatus, updateBatteryStatus },
        },
        { provide: DeviceBatteryHealthControllerService, useValue: { updateBattery } },
      ],
    });

    fixture = TestBed.createComponent(Battery);
    fixture.componentRef.setInput('device', DEVICE);
    component = fixture.componentInstance;
    changed = 0;
    component.changed.subscribe(() => changed++);
    fixture.detectChanges();
  });

  it('knows the id of the device', () => {
    expect(component.deviceId()).toBe(7);
  });

  it('starts editing the health with the current values', () => {
    component.activateBatteryEditMode();

    expect(component.batteryEditModeActive()).toBe(true);
    expect(component.batteryForm.value).toEqual({ newCycleCount: 150, newMaximumCapacity: 88 });
  });

  it('accepts a capacity from 0 to 100 and at least one cycle', () => {
    const { newMaximumCapacity, newCycleCount } = component.batteryForm.controls;

    newMaximumCapacity.setValue(101);
    newCycleCount.setValue(0);
    expect(component.batteryForm.valid).toBe(false);

    newMaximumCapacity.setValue(100);
    newCycleCount.setValue(1);
    expect(component.batteryForm.valid).toBe(true);
  });

  it('saves the battery health and reports the change', () => {
    component.activateBatteryEditMode();
    component.batteryForm.setValue({ newMaximumCapacity: 80, newCycleCount: 300 });

    component.changeBattery();

    expect(updateBattery).toHaveBeenCalledWith(7, { cycleCount: 300, maximumCapacity: 80 });
    expect(component.batteryEditModeActive()).toBe(false);
    expect(changed).toBe(1);
  });

  it('loads the battery states when editing the status', () => {
    component.activateBatteryStatusEditMode();

    expect(component.batteryStatusEditModeActive()).toBe(true);
    expect(component.batteryStatusForm.value).toEqual({ newBatteryStatusId: 2 });
    expect(component.deviceBatteryStatus()).toEqual([{ id: 1, name: 'Replaced' }]);
  });

  it('requires a battery status', () => {
    component.batteryStatusForm.controls.newBatteryStatusId.setValue(null);

    expect(component.batteryStatusForm.valid).toBe(false);
  });

  it('saves the selected battery status and reports the change', () => {
    component.activateBatteryStatusEditMode();
    component.batteryStatusForm.setValue({ newBatteryStatusId: '1' as unknown as number });

    component.changeBatteryStatus();

    expect(updateBatteryStatus).toHaveBeenCalledWith(7, { batteryStatusId: 1 });
    expect(component.batteryStatusEditModeActive()).toBe(false);
    expect(changed).toBe(1);
  });
});
