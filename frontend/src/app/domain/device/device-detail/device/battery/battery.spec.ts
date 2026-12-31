import { ComponentFixture, TestBed } from '@angular/core/testing';
import {
  DeviceBaseDetailsResponse,
  DeviceBatteryHealthControllerService,
  DeviceBatteryStatusControllerService,
} from '@api/device';
import { of } from 'rxjs';
import { FakeStompService } from '../../../../../../testing/fake-stomp-service';
import { StompService } from '../../../../../websocket/stomp-service';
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
  let stomp: FakeStompService;

  beforeEach(() => {
    updateBattery.mockReset().mockReturnValue(of(undefined));
    updateBatteryStatus.mockReset().mockReturnValue(of(undefined));
    getAllBatteryStatus.mockReset().mockReturnValue(of([{ id: 1, name: 'Replaced' }]));
    stomp = new FakeStompService();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        {
          provide: DeviceBatteryStatusControllerService,
          useValue: { getAllBatteryStatus, updateBatteryStatus },
        },
        { provide: DeviceBatteryHealthControllerService, useValue: { updateBattery } },
      ],
    });

    fixture = TestBed.createComponent(Battery);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.componentRef.setInput('device', DEVICE);
    component = fixture.componentInstance;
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

  it('saves the battery health', () => {
    component.activateBatteryEditMode();
    component.batteryForm.setValue({ newMaximumCapacity: 80, newCycleCount: 300 });

    component.changeBattery();

    expect(updateBattery).toHaveBeenCalledWith(7, { cycleCount: 300, maximumCapacity: 80 });
    expect(component.batteryEditModeActive()).toBe(false);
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

  it('saves the selected battery status', () => {
    component.activateBatteryStatusEditMode();
    component.batteryStatusForm.setValue({ newBatteryStatusId: '1' as unknown as number });

    component.changeBatteryStatus();

    expect(updateBatteryStatus).toHaveBeenCalledWith(7, { batteryStatusId: 1 });
    expect(component.batteryStatusEditModeActive()).toBe(false);
  });

  it('shows the battery health pushed over the websocket', () => {
    stomp.emit('/topic/devices/7/battery-health', {
      maximumCapacity: 79,
      cycleCount: 1001,
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('79 %');
    expect(fixture.nativeElement.textContent).toContain('1001');
  });

  it('shows and clears the battery status pushed over the websocket', () => {
    stomp.emit('/topic/devices/7/battery-status', { id: 1, name: 'Replaced' });
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Replaced');

    stomp.emit('/topic/devices/7/battery-status', null);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).not.toContain('Replaced');
  });
});
